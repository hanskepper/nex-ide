CREATE TABLE public.runner_tasks (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    build_id UUID REFERENCES public.builds(id) ON DELETE CASCADE NOT NULL,
    runner_id UUID REFERENCES public.runners(id) ON DELETE SET NULL,
    status TEXT DEFAULT 'QUEUED' CHECK (status IN ('QUEUED', 'RUNNING', 'COMPLETED', 'FAILED')),
    assigned_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE
);
ALTER TABLE public.runner_tasks ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can view tasks of own builds" ON public.runner_tasks FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = runner_tasks.build_id AND projects.owner_id = auth.uid())
);