
    create table application_screening (
        id uuid not null,
        created_at timestamp(6) with time zone not null,
        created_by varchar(255) not null,
        deleted_at timestamp(6) with time zone,
        updated_at timestamp(6) with time zone not null,
        updated_by varchar(255) not null,
        education_match_score integer,
        experience_match_score integer,
        overall_score integer not null,
        screening_version integer default 1,
        skills_match_score integer,
        summary TEXT,
        application_id uuid not null,
        primary key (id)
    );

    create table application_screening_concerns (
        application_screening_id uuid not null,
        concerns varchar(255)
    );

    create table application_screening_matched_skills (
        application_screening_id uuid not null,
        matched_skills varchar(255)
    );

    create table application_screening_missing_skills (
        application_screening_id uuid not null,
        missing_skills varchar(255)
    );

    create table application_screening_strengths (
        application_screening_id uuid not null,
        strengths varchar(255)
    );

    alter table if exists application_screening 
       add constraint FKq6t1cweovwok6tn53g1ihriw2 
       foreign key (application_id) 
       references applications;

    alter table if exists application_screening_concerns 
       add constraint FKt10tfs0v88rdil64humtcf5go 
       foreign key (application_screening_id) 
       references application_screening;

    alter table if exists application_screening_matched_skills 
       add constraint FKfag9ijn4ousdcok0k30a386ik 
       foreign key (application_screening_id) 
       references application_screening;

    alter table if exists application_screening_missing_skills 
       add constraint FKsx6k564hyxia6vt5nibswvs5u 
       foreign key (application_screening_id) 
       references application_screening;

    alter table if exists application_screening_strengths 
       add constraint FKbeb27vu5m5c4sk7e3o0qfbryy 
       foreign key (application_screening_id) 
       references application_screening;
