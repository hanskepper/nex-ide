CREATE TABLE public.builds (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    project_id UUID REFERENCES public.projects(id) ON DELETE CASCADE NOT NULL,
    build_type TEXT CHECK (build_type IN ('DEBUG', 'RELEASE', 'AAB')),
    status TEXT DEFAULT 'QUEUED' CHECK (status IN ('QUEUED', 'PREPARING', 'BUILDING', 'VERIFYING', 'COMPLETED', 'FAILED', 'CANCELLED')),
    triggered_by UUID REFERENCES public.profiles(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE
);
ALTER TABLE public.builds ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can view builds of own projects" ON public.builds FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = builds.project_id AND owner_id = auth.uid())
);