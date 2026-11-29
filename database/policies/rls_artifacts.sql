CREATE POLICY "Users can view artifacts of own builds" ON public.build_artifacts FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = build_artifacts.build_id AND projects.owner_id = auth.uid())
);