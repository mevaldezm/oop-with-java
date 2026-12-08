# Terminal 1 (Host - plays X, goes first)
mvn -q compile exec:java "-Dexec.args=--host 5000"

# Terminal 2 (Client - plays O, goes second)
mvn -q exec:java "-Dexec.args=--join localhost 5000"

# Single-player vs Computer directly
mvn -q compile exec:java "-Dexec.args=--ai"

# Play in the browser vs Computer (then open http://localhost:8080/)
mvn -q compile exec:java "-Dexec.args=--web"

# Browser + network: add --web in front of --host / --join
mvn -q compile exec:java "-Dexec.args=--web --host 5000"
