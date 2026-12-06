CREATE INDEX idx_submissions_user_created ON submissions (user_id, created_at DESC);

CREATE INDEX idx_submissions_problem_created ON submissions (problem_id, created_at DESC);