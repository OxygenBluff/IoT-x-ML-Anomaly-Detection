#IOT ISLOATION FOREST 
import numpy as np 
import pandas as pd

import io 
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

from sklearn.model_selection import train_test_split

from sklearn.ensemble import IsolationForest
from sklearn.metrics import classification_report,precision_recall_fscore_support,roc_auc_score
from sklearn.preprocessing import StandardScaler

from sqlalchemy import create_engine, text

import os 
from pathlib import Path 
from dotenv import load_dotenv

#we got a View for a unified .. View ! 
# --- ISOLATION FOREST SIGNALS --- 
#NODE 1: Flat sensor / zero gap too long OR Gate open, yet climate doesn't budge
#NODE 2: Proximity < 50 cm while gate stays close OR Gate stuck open too long (15–30 mins vs. 8s normal)
#NODE 3: Flash / weak-light alerts 
#NODE 4: Distance < 50 cm when hc passes:

#.env file is one folder up the hierarchy 
load_dotenv(Path(__file__).resolve().parent.parent /".env")

DB_URL = f"postgresql+psycopg://{os.environ['DB_USER']}:{os.environ['DB_PASSWORD']}@localhost:5432/{os.environ['DB_NAME']}"

engine= create_engine(DB_URL)

def load_run(run_id: str, table:str) -> pd.DataFrame: 
    query = text(f"""
        SELECT * 
        FROM {table}
        WHERE run_id = :run_id
        ORDER BY sequence ASC
        """
    )
    #Table -> {}.. i'm just done
    #as df  
    df=pd.read_sql(query,engine,params={"run_id":run_id})

    return df.sort_values("sequence").reset_index(drop=True)

#From booleans to NUMERIC (0/1) -> returns a copy of the dataFrame 
def make_features (raw:pd.DataFrame) -> pd.DataFrame:
    df=raw.copy()

    bool_cols = [
        "gate1_open", "gate2_open",
        "flash_alert", "weak_light_alert",
        "hc1_passed", "hc2_passed", "hc3_passed",
        "package_detected",
    ]

    for col in bool_cols:
        if col in df.columns:
            df[col] =df[col].fillna(False).astype(int)

    f = pd.DataFrame(index=df.index)

    #NOW BUILDING THE SIGNALS ON THIS NEW DATAFRAME! 
    #new cols based on the signals ! 
    f["temp_gap"] = df["temp1"] - df["temp2"]
    f["hum_gap"] = df["humidity1"] - df["humidity2"]
    #delta 
    f["temp_delta_abs"] = df["temp1"].diff().abs()
    f["hum_delta_abs"] = df["humidity1"].diff().abs()

    #either door open
    any_gate_open = ((df["gate1_open"] == 1) | (df["gate2_open"] == 1)).astype(int)
    f["any_gate_open"] = any_gate_open

    #
    near1 = (df["gate_dist1"] < 50) & (df["gate1_open"] == 0)
    near2 = (df["gate_dist2"] < 50) & (df["gate2_open"] == 0)
    f["gate_closed_near"] = (near1 | near2).astype(int)

    # Consecutive 3-second steps where at least one gate stays open
    open_groups = (any_gate_open == 0).cumsum()
    f["gate_open_streak"] = any_gate_open.groupby(open_groups).cumsum()
    #300 ticks = 900s (15 mins is the trigger for a red flag)

    #flash 
    f["flash_alert"] = df["flash_alert"]
    f["weak_light_alert"] = df["weak_light_alert"]
    f["light_events"] = df["light_events"].fillna(0)
    f["weak_light_events"] = df["weak_light_events"].fillna(0)
    f["ldr_mean"] = df[["ldr1", "ldr2", "ldr3"]].mean(axis=1)

    hc_near_50 = (
        ((df["hc1_passed"] == 1) & (df["dist1_cm"] < 50))
        | ((df["hc2_passed"] == 1) & (df["dist2_cm"] < 50))
        | ((df["hc3_passed"] == 1) & (df["dist3_cm"] < 50))
    )
    f["hc_under_50"] = hc_near_50.astype(int)
    f["package_detected"] = df["package_detected"]

    # Row 0 has NaN from .diff() -> drop the first step 
    return f.iloc[1:].reset_index(drop=True)

   

#OUR USUAL ML NOW -> TRAINING DATA
normal_run=load_run("normal-v2-train-01",table="v_iot_data")
X_train = make_features(normal_run)

model=IsolationForest(
    n_estimators=200,
    contamination="auto",
    random_state=42,
)
#TRAINING
model.fit(X_train)

def evaluate(run_id:str,table="iot_test_data"):
    #TEST DATA -> Postgres
    test_data=load_run("test-data-01",table=table)

    #Just in case
    if(test_data.empty): 
        return None
    
    X_test=make_features(test_data) #well.. THE FEATURE ENGINEERING! 

    
    #is_attack label colum -> locate 1 to end BUT the diff -> drops the first row so RESET again.. 
    y_true=test_data["is_attack"].iloc[1:].reset_index(drop=True).astype(bool)

    is_anomaly =model.predict(X_test) == -1

    scores=model.decision_function(X_test)
    #? -> one number PER ROW -> how normal a ROw is , negative = anomaly so a quantifier ?

    report = classification_report(
        y_true,is_anomaly,target_names=["normal","attack"],
        zero_division=0,output_dict=True
    )
    results = pd.DataFrame({"is_anomaly": is_anomaly, "score": scores.round(3)})
    return report, results
    # TWO OUTPUTS


def make_plot(results) -> bytes:
    fig, ax = plt.subplots(figsize=(8, 5))

    normal_pts = results[~results["is_anomaly"]]
    anom_pts = results[results["is_anomaly"]]

    ax.scatter(normal_pts.index, normal_pts["score"], label="Normal (1)", alpha=0.8)
    ax.scatter(anom_pts.index, anom_pts["score"], label="Anomaly (-1)", marker="x", s=80)
    
    ax.axhline(0.0, linestyle="--", linewidth=1)
    ax.set(xlabel="Sample Index", ylabel="IsolationForest Decision Score",
           title="Orchid Warehouse Anomaly Scores")
    ax.legend()

    buf = io.BytesIO()
    fig.savefig(buf, format="png", bbox_inches="tight")
    plt.close(fig)
    return buf.getvalue()
    











#flagged = int(is_anomaly.sum()) #NUMPY INTEGER NOT THE SAME AS PYTHON INT  HUH ??
#print("Anomalies detected:", is_anomaly.any(), f"({flagged} of {len(is_anomaly)} rows)")






#print(classification_report(y_true, is_anomaly, target_names=["normal", "attack"], zero_division=0))


#DATAFRAME for the results -> anomaly flag + score why not also roudned 
#results = pd.DataFrame({"is_anomaly": is_anomaly, "score": scores.round(3)})


#plt.figure(figsize=(8, 5))
#normal_pts = results[~results["is_anomaly"]]
#anom_pts = results[results["is_anomaly"]] 
#.. that's atually FILTERING! "Boolean indexing" ?

# ~ = NOT but for arrays..

#plt.scatter(normal_pts.index, normal_pts["score"], label="Normal (1)", alpha=0.8)
#plt.scatter(anom_pts.index, anom_pts["score"], label="Anomaly (-1)", marker="x", s=80)
#plt.axhline(0.0, linestyle="--", linewidth=1)
#plt.xlabel("Sample Index")
#plt.ylabel("IsolationForest Decision Score")
#plt.title("Orchid Warehouse Anomaly Scores")
#plt.legend()
#plt.tight_layout()
#plt.show()

