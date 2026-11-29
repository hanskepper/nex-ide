CREATE OR REPLACE FUNCTION purge_expired_artifacts()
RETURNS void AS $$
BEGIN
    DELETE FROM public.build_artifacts
    WHERE build_id IN (
        SELECT b.id FROM public.builds b
        JOIN public.artifact_retention_policies arp ON b.project_id = arp.project_id
        WHERE b.completed_at < NOW() - (arp.retention_days || ' days')::INTERVAL
    );
END;
$$ LANGUAGE plpgsql;