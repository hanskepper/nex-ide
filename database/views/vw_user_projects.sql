CREATE OR REPLACE VIEW public.vw_user_projects AS
SELECT 
    p.id AS project_id,
    p.name AS project_name,
    p.description,
    p.project_type,
    pr.username AS owner_username,
    p.created_at,
    p.updated_at
FROM public.projects p
JOIN public.profiles pr ON p.owner_id = pr.id;