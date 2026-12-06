DROP INDEX idx_submissions_user_created;

DROP INDEX idx_submissions_problem_created;

CREATE INDEX idx_submissions_user_submission
ON submissions (user_id, id DESC);

CREATE INDEX idx_submissions_problem_submission
ON submissions (problem_id, id DESC);

CREATE INDEX idx_submissions_user_problem_submission
ON submissions (user_id, problem_id, id DESC);