INSERT INTO public.artifact_retention_policies (project_id, retention_days)
SELECT id, 30 FROM public.projects
ON CONFLICT DO NOTHING;