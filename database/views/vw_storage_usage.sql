CREATE OR REPLACE VIEW public.vw_storage_usage AS
SELECT 
    p.owner_id,
    COUNT(ba.id) AS total_artifacts,
    COALESCE(SUM(ba.file_size), 0) AS total_storage_bytes
FROM public.build_artifacts ba
JOIN public.builds b ON ba.build_id = b.id
JOIN public.projects p ON b.project_id = p.id
GROUP BY p.owner_id;