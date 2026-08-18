DELETE FROM preview_audits;
DELETE FROM accounts;
INSERT INTO accounts (id, display_name, balance_cents) VALUES
  (1, 'Ada Lovelace', 4200),
  (2, 'Grace Hopper', 7300),
  (3, 'Linus Torvalds', 1100);
