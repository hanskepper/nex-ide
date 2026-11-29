CREATE OR REPLACE FUNCTION calculate_user_storage(p_user_id UUID)
RETURNS BIGINT AS $$
DECLARE
    total_size BIGINT;
BEGIN
    SELECT COALESCE(SUM(file_size), 0) INTO total_size
    FROM public.build_artifacts ba
    JOIN public.builds b ON ba.build_id = b.id
    JOIN public.projects p ON b.project_id = p.id
    WHERE p.owner_id = p_user_id;
    
    RETURN total_size;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;