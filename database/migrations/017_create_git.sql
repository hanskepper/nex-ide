CREATE TABLE public.git_connections (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    user_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE NOT NULL,
    provider TEXT CHECK (provider IN ('GITHUB', 'GITLAB', 'BITBUCKET')),
    access_token TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);
ALTER TABLE public.git_connections ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can manage own git connections" ON public.git_connections FOR ALL USING (auth.uid() = user_id);