CREATE POLICY "Users can manage files of own projects" ON public.project_files FOR ALL USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = project_files.project_id AND owner_id = auth.uid())
);