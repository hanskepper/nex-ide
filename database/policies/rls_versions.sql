CREATE POLICY "Users can view versions of own projects" ON public.project_versions FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = project_versions.project_id AND owner_id = auth.uid())
);