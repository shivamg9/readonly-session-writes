"""Verifier tests for the three-object isolated preview and bookkeeping scenario.

The application runs from a fresh H2 database. Assertions cover the externally
observable preview, required audit and bookkeeping writes, preserved display
state, and managed objects read later in the scenario.
"""

import re
import subprocess
from functools import lru_cache
from pathlib import Path

APP = Path("/app")
EXPECTED_PREVIEW = (
    "PREVIEW: Ada Lovelace [PREVIEW: Ada compiler notes] {PREVIEW: Ada 1843 order} ($42.00)"
)
EXPECTED_ACCOUNTS = (
    "1:Ada Lovelace:4200:1,2:Grace Hopper:7300:0,3:Linus Torvalds:1100:0"
)
EXPECTED_PROFILES = (
    "1:Ada compiler notes:audit-1,2:Grace systems notes:none,3:Linus kernel notes:none"
)
EXPECTED_ORDER_SUMMARIES = (
    "1:Ada 1843 order:1,2:Grace 1952 order:0,3:Linus 1991 order:0"
)


def _run_scenario():
    """Run the packaged scenario against a newly initialized embedded database."""
    return subprocess.run(
        ["bash", "/app/run-scenario.sh"],
        check=True,
        cwd=APP,
        text=True,
        capture_output=True,
        timeout=90,
    ).stdout


@lru_cache(maxsize=1)
def _scenario_result():
    """Extract the scenario contract after Spring Boot's diagnostic SQL output."""
    output = _run_scenario()
    match = re.search(
        r"preview=(.+)\n"
        r"audit_count=(\d+)\n"
        r"accounts=(.+)\n"
        r"profiles=(.+)\n"
        r"order_summaries=(.+)\n"
        r"managed_account=(.+)\n"
        r"managed_profile=(.+)\n"
        r"managed_order_summary=(.+)",
        output,
    )
    assert match, f"Scenario result was not printed. Output:\n{output}"
    return match.groups()


def test_preview_value_is_preserved():
    """The preview keeps both temporary display decorations and the account amount."""
    preview, _, _, _, _, _, _ = _scenario_result()
    assert preview == EXPECTED_PREVIEW


def test_audit_write_still_happens():
    """The separate audit path creates exactly one audit row during the scenario."""
    _, audit_count, _, _, _, _, _ = _scenario_result()
    assert audit_count == "1"


def test_display_data_is_not_persisted_but_account_bookkeeping_is():
    """Account display data stays original while its required preview count is persisted."""
    _, _, accounts, _, _, _, _ = _scenario_result()
    assert accounts == EXPECTED_ACCOUNTS


def test_profile_display_data_is_not_persisted_but_profile_bookkeeping_is():
    """Profile display data stays original while its required audit code is persisted."""
    _, _, _, profiles, _, _, _ = _scenario_result()
    assert profiles == EXPECTED_PROFILES


def test_order_summary_display_data_is_not_persisted_but_receipt_is():
    """Order display data stays original while its required preview receipt is persisted."""
    _, _, _, _, order_summaries, _, _, _ = _scenario_result()
    assert order_summaries == EXPECTED_ORDER_SUMMARIES


def test_later_reads_remain_managed_and_consistent():
    """Later reads expose all managed objects with original display values, not preview state."""
    _, _, _, _, _, managed_account, managed_profile, managed_order_summary = _scenario_result()
    assert managed_account == "true:Ada Lovelace"
    assert managed_profile == "true:Ada compiler notes"
    assert managed_order_summary == "true:Ada 1843 order"
