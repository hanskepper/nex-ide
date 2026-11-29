CREATE TABLE public.build_steps (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    build_id UUID REFERENCES public.builds(id) ON DELETE CASCADE NOT NULL,
    step_name TEXT NOT NULL,
    status TEXT CHECK (status IN ('PENDING', 'RUNNING', 'SUCCESS', 'FAILED')),
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE
);
ALTER TABLE public.build_steps ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can view build steps of own builds" ON public.build_steps FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = build_steps.build_id AND projects.owner_id = auth.uid())
);