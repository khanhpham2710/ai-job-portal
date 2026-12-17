
    create table application_notes (
        id uuid not null,
        created_at timestamp(6) with time zone not null,
        created_by varchar(255) not null,
        deleted_at timestamp(6) with time zone,
        updated_at timestamp(6) with time zone not null,
        updated_by varchar(255) not null,
        added_by_user_id uuid not null,
        content TEXT not null,
        application_id uuid not null,
        primary key (id)
    );

    create table applications (
        id uuid not null,
        created_at timestamp(6) with time zone not null,
        created_by varchar(255) not null,
        deleted_at timestamp(6) with time zone,
        updated_at timestamp(6) with time zone not null,
        updated_by varchar(255) not null,
        available_from date,
        candidate_id uuid not null,
        cover_letter varchar(255),
        expected_salary numeric(38,2),
        is_starred boolean,
        job_id uuid not null,
        resume_id bigint not null,
        status varchar(255) not null check ((status in ('PENDING','REVIEWING','SHORTLISTED','INTERVIEW_SCHEDULED','REJECTED','HIRED','WITHDRAWN'))),
        temp smallint check ((temp between 0 and 0)),
        withdrawn_at timestamp(6),
        withdrawn_reason varchar(255),
        primary key (id)
    );

    alter table if exists application_notes 
       add constraint FKg6glly5kus12knbimgvuox697 
       foreign key (application_id) 
       references applications;
