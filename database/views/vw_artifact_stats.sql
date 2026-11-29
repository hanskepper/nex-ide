CREATE OR REPLACE VIEW public.vw_artifact_stats AS
SELECT 
    DATE_TRUNC('day', created_at) AS build_date,
    COUNT(id) AS total_builds,
    SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS successful_builds,
    SUM(CASE WHEN status = 'FAILED' THEN 1 ELSE 0 END) AS failed_builds
FROM public.builds
GROUP BY DATE_TRUNC('day', created_at);