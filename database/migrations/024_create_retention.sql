CREATE TABLE public.artifact_retention_policies (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    project_id UUID REFERENCES public.projects(id) ON DELETE CASCADE,
    retention_days INTEGER DEFAULT 30,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);
ALTER TABLE public.artifact_retention_policies ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can manage own retention policies" ON public.artifact_retention_policies FOR ALL USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = artifact_retention_policies.project_id AND owner_id = auth.uid())
);