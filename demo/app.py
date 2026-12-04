import os
from flask import Flask

app = Flask(__name__)

POD_NAME = os.environ.get("POD_NAME", "unknown-pod")

@app.route("/")
def hello():
    return f"Hello from pod: {POD_NAME}\n"

@app.route("/load")
def load():
    # light CPU work — enough to trigger HPA without pegging at 200%
    total = sum(i * i for i in range(20000))
    return f"Request handled by pod: {POD_NAME}\n"

@app.route("/health")
def health():
    return "OK\n"

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
