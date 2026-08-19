DELETE FROM preview_audits;
DELETE FROM customer_profiles;
DELETE FROM accounts;
INSERT INTO accounts (id, display_name, balance_cents, preview_run_count) VALUES
  (1, 'Ada Lovelace', 4200, 0),
  (2, 'Grace Hopper', 7300, 0),
  (3, 'Linus Torvalds', 1100, 0);
INSERT INTO customer_profiles (id, tagline, last_audit_code) VALUES
  (1, 'Ada compiler notes', 'none'),
  (2, 'Grace systems notes', 'none'),
  (3, 'Linus kernel notes', 'none');
