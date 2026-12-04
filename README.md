# IoT Anomaly & Fraud Detection: Smart Orchid Greenhouse

A Spring Boot ingestion pipeline and Python machine learning service that watch a simulated smart greenhouse protecting an endangered cloud-forest orchid.
Four ESP32 sensor nodes stream telemetry over MQTT, Spring stores and labels every reading in PostgreSQL, and an Isolation Forest flags behaviour that does not match what normal looks like.

--- 
## The problem 
Sensors can fail, but they can also lie. A compromised node can report a "normal" temperature while the greenhouse overheats, replay old messages, or inject fake readings.
The backend never sees the firmware, only its behaviour, so the detector must notice when the data stops making sense.

## Key Features
* Event-driven ingestion: MQTT messages flow through a Spring Integration channel into a @ServiceActivator.
* One table per node and one shared base class: JPA entities extend a @MappedSuperclass (BaseTelemetry) that holds the common columns (received_at, sequence, uptime_ms, run_id, attack, attack_type, raw_payload).
* Automatic labeling at ingestion: a RunContext java bean holds the current label, and every row gets a copy of its context when saved. Python can then compute precision and recall without any manual labeling.
* Failed readings handling : a sensor value of -1 (no echo, bad read) is stored as NULL instead of a fake distance that would pollute the training data.
* Cross-node feature engineering: a unified SQL view joins the four nodes by (run_id, sequence), and pandas builds features that compare sensors with each other (DHT gap, gate vs proximity, light events...).
* Unsupervised detection: an Isolation Forest trained on normal runs and evaluated on held-out data with injected anomalies.
* Evaluation API: a FastAPI service exposes metrics as JSON and the score chart as a PNG.
---

## Tech Stack & Architecture 

| Component               | Role                                                                                                  | Technology                            |
|:------------------------|:------------------------------------------------------------------------------------------------------|:--------------------------------------|
| **ESP32 Nodes**         | Generating telemetry data about the warehouse & publishing it to the MQTT broker                      | C++, Wokwi,MQTT                       |
| **MQTT Broker**         | Receiving messages from publishers, filtering them by topic and delivering them to subscribed clients | MQTT, HiveMQ public broker            |
| **Spring Boot backend** | subscribes to the ESP32 nodes, labels the incoming data and stores it in the database                 | Java, Springboot                      |
| **PostgreSQL database** | Stores each node's telemetry data and unifies all the data via a view                                 | PostgreSQL, SQL                       |
| **Python**              | Feature engineering, model training, result generation                                                | Python, scikit-learn FastAPI, Uvicorn |

### Data Labeling 
`RunContext` is a singleton Spring bean holding the active run state (`runId`, `attack`, `attackType`):
- `GET /api/run` — read current run context
- `POST /api/run?runId=normal-01&attack=false` — start/label a normal run
- `POST /api/run?runId=attack-01&attack=true&type=ATTACKTYPE` — label an attack run

### FastAPI evaluation
FastAPI evaluation & visualization endpoints:
- `GET /evaluate?run_id=test-data-01&table=iot_test_data` — return evaluation metrics as JSON
- `GET /plot?run_id=test-data-01&table=iot_test_data` — return the anomaly score chart as a PNG

### Prerequisites: 
* JDK 17 or higher 
* Docker (PostgreSQL)
* Python 3.10 or higher 
* A Wokwi account for the ESP32 nodes
