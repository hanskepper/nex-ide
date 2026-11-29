CREATE TABLE public.sync_operations (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    project_id UUID REFERENCES public.projects(id) ON DELETE CASCADE NOT NULL,
    device_id UUID REFERENCES public.devices(id) ON DELETE CASCADE,
    operation_type TEXT CHECK (operation_type IN ('CREATE', 'UPDATE', 'DELETE')),
    file_path TEXT NOT NULL,
    payload JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);
ALTER TABLE public.sync_operations ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can manage sync ops of own projects" ON public.sync_operations FOR ALL USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = sync_operations.project_id AND owner_id = auth.uid())
);