"""Verifier tests for the read-only session write scenario.

The application is executed from a fresh H2 database. Assertions inspect the
observable scenario result and the resulting database, so the preview must
remain useful while all original account state remains intact.
"""

import re
import subprocess
from pathlib import Path

APP = Path("/app")
SOURCE = APP / "src/main/java/com/example/preview/PreviewService.java"
EXPECTED_ACCOUNTS = "1:Ada Lovelace:4200,2:Grace Hopper:7300,3:Linus Torvalds:1100"
EXPECTED_PREVIEW = "PREVIEW: Ada Lovelace ($42.00)"


def _run_scenario():
    """Run the packaged scenario against a newly initialized embedded database."""
    return subprocess.run(
        ["bash", "/app/run-scenario.sh"],
        check=True,
        cwd=APP,
        text=True,
        capture_output=True,
        timeout=35,
    ).stdout


def _scenario_result():
    """Extract the concise result contract printed after Hibernate's diagnostic logs."""
    output = _run_scenario()
    match = re.search(r"preview=(.+)\naudit_count=(\d+)\naccounts=(.+)", output)
    assert match, f"Scenario result was not printed. Output:\n{output}"
    return match.groups()


def test_preview_value_is_preserved():
    """The preview still exposes the temporary decorated account name and amount."""
    preview, _, _ = _scenario_result()
    assert preview == EXPECTED_PREVIEW


def test_audit_write_still_happens():
    """The separate write path creates exactly one audit row during the scenario."""
    _, audit_count, _ = _scenario_result()
    assert audit_count == "1"


def test_no_account_state_changes_after_preview_and_query():
    """No account may retain the preview-only name after the shared-session query."""
    _, _, accounts = _scenario_result()
    assert accounts == EXPECTED_ACCOUNTS


def test_read_only_preview_remains_a_real_entity_mutation():
    """The read-only method still performs its preview mutation rather than deleting it."""
    source = SOURCE.read_text()
    assert "@Transactional(readOnly = true)" in source
    assert 'account.setDisplayName("PREVIEW: " + account.getDisplayName());' in source


def test_preview_entity_is_isolated_before_mutation():
    """The entity used for the temporary preview is detached before it is changed."""
    source = SOURCE.read_text()
    loaded_at = source.index("Account account = accounts.findById(accountId).orElseThrow();")
    detached_at = source.index("entityManager.detach(account);")
    mutated_at = source.index('account.setDisplayName("PREVIEW: " + account.getDisplayName());')
    assert loaded_at < detached_at < mutated_at
