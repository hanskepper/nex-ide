CREATE POLICY "Users can view builds of own projects" ON public.builds FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = builds.project_id AND owner_id = auth.uid())
);