CREATE OR REPLACE FUNCTION cleanup_old_builds()
RETURNS void AS $$
BEGIN
    DELETE FROM public.builds 
    WHERE created_at < NOW() - INTERVAL '30 days' 
    AND status IN ('COMPLETED', 'FAILED', 'CANCELLED');
END;
$$ LANGUAGE plpgsql;