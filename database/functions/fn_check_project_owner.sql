CREATE OR REPLACE FUNCTION check_project_owner(p_project_id UUID, p_user_id UUID)
RETURNS BOOLEAN AS $$
DECLARE
    is_owner BOOLEAN;
BEGIN
    SELECT EXISTS (
        SELECT 1 FROM public.projects 
        WHERE id = p_project_id AND owner_id = p_user_id
    ) INTO is_owner;
    RETURN is_owner;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;