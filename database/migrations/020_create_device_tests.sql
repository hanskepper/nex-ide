CREATE TABLE public.device_tests (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    build_id UUID REFERENCES public.builds(id) ON DELETE CASCADE NOT NULL,
    device_name TEXT,
    test_status TEXT CHECK (test_status IN ('PASSED', 'FAILED', 'SKIPPED')),
    logs TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);
ALTER TABLE public.device_tests ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can view tests of own builds" ON public.device_tests FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = device_tests.build_id AND projects.owner_id = auth.uid())
);