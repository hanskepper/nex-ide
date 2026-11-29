CREATE TABLE public.signing_keys (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    owner_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE NOT NULL,
    alias TEXT NOT NULL,
    keystore_url TEXT NOT NULL,
    encrypted_password TEXT NOT NULL,
    certificate_data JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);
ALTER TABLE public.signing_keys ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can manage own signing keys" ON public.signing_keys FOR ALL USING (auth.uid() = owner_id);