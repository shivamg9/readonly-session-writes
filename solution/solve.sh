#!/bin/bash
# Oracle: calculate the temporary preview from un-managed copies only.
set -euo pipefail

TARGET=/app/src/main/java/com/example/preview/PreviewService.java
python3 - "$TARGET" <<'PY'
from pathlib import Path
import sys

path = Path(sys.argv[1])
text = path.read_text()
old = """        Account account = accounts.findById(accountId).orElseThrow();
        CustomerProfile profile = profiles.findById(accountId).orElseThrow();
        account.setDisplayName("PREVIEW: " + account.getDisplayName());
        profile.setTagline("PREVIEW: " + profile.getTagline());
        String preview = account.getDisplayName() + " [" + profile.getTagline() + "] ($"
            + (account.getBalanceCents() / 100) + ".00)";
"""
new = """        Account account = accounts.findById(accountId).orElseThrow();
        CustomerProfile profile = profiles.findById(accountId).orElseThrow();
        Account previewAccount = account.previewCopy();
        CustomerProfile previewProfile = profile.previewCopy();
        previewAccount.setDisplayName("PREVIEW: " + previewAccount.getDisplayName());
        previewProfile.setTagline("PREVIEW: " + previewProfile.getTagline());
        String preview = previewAccount.getDisplayName() + " [" + previewProfile.getTagline() + "] ($"
            + (previewAccount.getBalanceCents() / 100) + ".00)";
"""
if old in text:
    path.write_text(text.replace(old, new))
PY
cd /app
mvn --batch-mode --no-transfer-progress package -DskipTests
bash /app/run-scenario.sh
