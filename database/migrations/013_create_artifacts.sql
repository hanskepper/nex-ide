CREATE TABLE public.build_artifacts (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    build_id UUID REFERENCES public.builds(id) ON DELETE CASCADE NOT NULL,
    file_name TEXT NOT NULL,
    file_size BIGINT,
    file_hash TEXT,
    storage_path TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);
ALTER TABLE public.build_artifacts ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can view artifacts of own builds" ON public.build_artifacts FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = build_artifacts.build_id AND projects.owner_id = auth.uid())
);