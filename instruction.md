The preview operation in `/app` is somehow changing persisted account data. A successful run must
still return the exact preview shown by the scenario, create its audit record, and leave every
account exactly as it was before the run. The final database state must match that contract even
though the preview and audit work share one request transaction.

Make the required change only under `/app/src/main/java/com/example/preview`, then run
`/app/run-scenario.sh`. The command prints the preview and the resulting database state.
