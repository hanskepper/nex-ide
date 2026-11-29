CREATE OR REPLACE VIEW public.vw_build_summary AS
SELECT 
    b.id AS build_id,
    p.name AS project_name,
    b.build_type,
    b.status,
    b.created_at,
    b.completed_at,
    (SELECT COUNT(*) FROM public.build_logs bl WHERE bl.build_id = b.id AND bl.log_level = 'ERROR') AS error_count
FROM public.builds b
JOIN public.projects p ON b.project_id = p.id;