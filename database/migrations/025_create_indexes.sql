-- Performance Indexes
CREATE INDEX idx_projects_owner ON public.projects(owner_id);
CREATE INDEX idx_project_files_project ON public.project_files(project_id);
CREATE INDEX idx_builds_project ON public.builds(project_id);
CREATE INDEX idx_build_logs_build ON public.build_logs(build_id);
CREATE INDEX idx_notifications_user ON public.notifications(user_id);
CREATE INDEX idx_runner_tasks_status ON public.runner_tasks(status);