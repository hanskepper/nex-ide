CREATE TABLE public.debug_sessions (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    build_id UUID REFERENCES public.builds(id) ON DELETE CASCADE NOT NULL,
    status TEXT CHECK (status IN ('ACTIVE', 'ENDED')),
    started_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL,
    ended_at TIMESTAMP WITH TIME ZONE
);
ALTER TABLE public.debug_sessions ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can view debug sessions of own builds" ON public.debug_sessions FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = debug_sessions.build_id AND projects.owner_id = auth.uid())
);