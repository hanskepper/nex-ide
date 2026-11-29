CREATE TABLE public.dependency_scans (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    project_id UUID REFERENCES public.projects(id) ON DELETE CASCADE NOT NULL,
    dependencies JSONB,
    vulnerabilities JSONB,
    scanned_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);
ALTER TABLE public.dependency_scans ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can view scans of own projects" ON public.dependency_scans FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = dependency_scans.project_id AND owner_id = auth.uid())
);