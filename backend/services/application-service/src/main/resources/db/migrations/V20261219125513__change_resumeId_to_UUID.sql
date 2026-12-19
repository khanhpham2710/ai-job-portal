alter table applications
    alter column resume_id DROP NOT NULL;

alter table applications
alter column resume_id TYPE UUID
USING NULL;

alter table applications
    alter column resume_id SET NOT NULL;