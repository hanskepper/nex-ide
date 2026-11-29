CREATE OR REPLACE FUNCTION create_project_version()
RETURNS TRIGGER AS $$
DECLARE
    next_version INTEGER;
BEGIN
    SELECT COALESCE(MAX(version_number), 0) + 1 INTO next_version 
    FROM public.project_versions 
    WHERE project_id = NEW.id;

    INSERT INTO public.project_versions (project_id, version_number, commit_message, snapshot_data)
    VALUES (NEW.id, next_version, 'Automatic snapshot', to_jsonb(NEW));
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;