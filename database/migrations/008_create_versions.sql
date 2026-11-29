CREATE TABLE public.project_versions (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    project_id UUID REFERENCES public.projects(id) ON DELETE CASCADE NOT NULL,
    version_number INTEGER NOT NULL,
    commit_message TEXT,
    snapshot_data JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);
ALTER TABLE public.project_versions ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can view versions of own projects" ON public.project_versions FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = project_versions.project_id AND owner_id = auth.uid())
);