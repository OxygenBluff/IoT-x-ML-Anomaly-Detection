from fastapi import FastAPI, HTTPException,Response
import engine 

app=FastAPI()

@app.get("/evaluate")
def evaluate(run_id:str,table:str="iot_test_data"):
    out = engine.evaluate(run_id,table)
    if out is None:
        raise HTTPException(404,"Bad run_id")
    report,results = out 
    flagged= int(results["is_anomaly"].sum())

    #DATA TYPE RETURNED -> JSON 

    return {
        "anomaly_detected": flagged > 0,
        "flagged": flagged,
        "rows": len(results),
        "attack": report["attack"],     # precision and  recall... 
        "normal": report["normal"],
        "accuracy": report["accuracy"],
    }


@app.get("/plot")
def plot(run_id :str, table: str="iot_test_data"):
    out=engine.evaluate(run_id)
    if out is None: 
        raise HTTPException(404,"Bad run_id")
    _,results  = out 
    return Response(content=engine.make_plot(results),media_type="image/png")


if __name__=="__main__":
    import uvicorn
    uvicorn.run(app,host="127.0.0.1",port=8000)