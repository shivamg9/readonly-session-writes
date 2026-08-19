The preview operation in /app is changing persisted account and profile display data. A successful
run must still return the exact preview shown by the scenario, create its audit record, preserve all
display data, and retain the scenario's required preview bookkeeping updates.

Make the required change only under /app/src/main/java/com/example/preview, then run
/app/run-scenario.sh. The command prints the preview and the resulting database state.
