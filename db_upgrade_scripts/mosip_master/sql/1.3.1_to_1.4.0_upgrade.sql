\c mosip_master

-- Spring Batch 6 (Spring Boot 4 upgrade) renamed BATCH_JOB_SEQ to BATCH_JOB_INSTANCE_SEQ.
ALTER SEQUENCE IF EXISTS master.batch_job_seq RENAME TO batch_job_instance_seq;
