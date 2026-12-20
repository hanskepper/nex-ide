-- ============================================================
-- NEX IDE - 003_storage.sql
-- 3 buckets Storage + policies
-- ============================================================

INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES
    ('nex-projects', 'nex-projects', false, 52428800, NULL),
    ('nex-artifacts', 'nex-artifacts', false, 209715200, NULL),
    ('nex-avatars', 'nex-avatars', true, 2097152, ARRAY['image/png','image/jpeg','image/webp'])
ON CONFLICT (id) DO NOTHING;

CREATE POLICY "Avatars are publicly viewable"
ON storage.objects FOR SELECT
USING (bucket_id = 'nex-avatars');

CREATE POLICY "Users can upload own avatar"
ON storage.objects FOR INSERT
WITH CHECK (
    bucket_id = 'nex-avatars'
    AND auth.uid()::text = (storage.foldername(name))[1]
);

CREATE POLICY "Users can manage own project files"
ON storage.objects FOR ALL
USING (
    bucket_id = 'nex-projects'
    AND auth.uid()::text = (storage.foldername(name))[1]
);

CREATE POLICY "Users can upload to own project folder"
ON storage.objects FOR INSERT
WITH CHECK (
    bucket_id = 'nex-projects'
    AND auth.uid()::text = (storage.foldername(name))[1]
);
