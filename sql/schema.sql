--
-- PostgreSQL database dump
--

\restrict tM10hCdhiUHjPenCi2inLKkZmrh4PqnopKmeQkJuUNpJV8xbA9KkXTdSvnoJCsO

-- Dumped from database version 18.7 (3190d2f)
-- Dumped by pg_dump version 18.7 (Homebrew)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: public; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA IF NOT EXISTS public;

--
-- Name: SCHEMA public; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON SCHEMA public IS 'standard public schema';


--
-- Name: create_bug_request(integer, text, text, text, text, text, text, text, text, text, timestamp with time zone, text, text, text); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.create_bug_request(p_author_id integer, p_kind_module text, p_title text, p_contact_name text, p_contact_dept text, p_contact_phone text, p_bug_where text, p_bug_steps text, p_bug_expected text, p_bug_actual text, p_bug_when timestamp with time zone, p_bug_severity text, p_bug_affected text, p_bug_links text) RETURNS integer
    LANGUAGE sql
    AS $$
    INSERT INTO public.requests (
        author_id, kind, kind_module, title,
        contact_name, contact_dept, contact_phone,
        bug_where, bug_steps, bug_expected, bug_actual,
        bug_when, bug_severity, bug_affected, bug_links
    )
    VALUES (
        p_author_id, 'bug', p_kind_module, p_title,
        p_contact_name, p_contact_dept, p_contact_phone,
        p_bug_where, p_bug_steps, p_bug_expected, p_bug_actual,
        p_bug_when, p_bug_severity, p_bug_affected, p_bug_links
    )
    RETURNING id;
$$;


--
-- Name: create_process_request(integer, text, text, text, text, text, text, jsonb, jsonb, text, jsonb, text, integer, text, jsonb, numeric, text, jsonb, text, text, text, text, text, text, text, text, text, text, text); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.create_process_request(p_author_id integer, p_kind text, p_kind_module text, p_title text, p_contact_name text, p_contact_dept text, p_contact_phone text, p_steps jsonb, p_participants jsonb, p_other_part text, p_systems jsonb, p_other_sys text, p_freq_n integer, p_freq_period text, p_role_times jsonb, p_wait_min numeric, p_wait_who text, p_problem_types jsonb, p_problem_example text, p_documents text, p_tobe text, p_rules text, p_rules_link text, p_opt_client text, p_opt_income text, p_opt_losses text, p_opt_target text, p_opt_deadline text, p_opt_links text) RETURNS integer
    LANGUAGE sql
    AS $$
    INSERT INTO public.requests (
        author_id, kind, kind_module, title,
        contact_name, contact_dept, contact_phone,
        steps, participants, other_part, systems, other_sys,
        freq_n, freq_period, role_times, wait_min, wait_who,
        problem_types, problem_example, documents,
        tobe, rules, rules_link,
        opt_client, opt_income, opt_losses,
        opt_target, opt_deadline, opt_links
    )
    VALUES (
        p_author_id,
        CASE
            WHEN p_kind IN ('new', 'improve') THEN p_kind
            ELSE NULL
        END,
        p_kind_module,
        p_title,
        p_contact_name,
        p_contact_dept,
        p_contact_phone,
        p_steps,
        p_participants,
        p_other_part,
        p_systems,
        p_other_sys,
        p_freq_n,
        p_freq_period,
        p_role_times,
        p_wait_min,
        p_wait_who,
        p_problem_types,
        p_problem_example,
        p_documents,
        p_tobe,
        p_rules,
        p_rules_link,
        p_opt_client,
        p_opt_income,
        p_opt_losses,
        p_opt_target,
        p_opt_deadline,
        p_opt_links
    )
    RETURNING id;
$$;


--
-- Name: create_process_request(integer, text, text, text, text, text, text, jsonb, jsonb, text, jsonb, text, integer, text, jsonb, numeric, text, jsonb, text, text, text, text, text, text, text, text, text, text, text, integer, integer, text); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.create_process_request(p_author_id integer, p_kind text, p_kind_module text, p_title text, p_contact_name text, p_contact_dept text, p_contact_phone text, p_steps jsonb, p_participants jsonb, p_other_part text, p_systems jsonb, p_other_sys text, p_freq_n integer, p_freq_period text, p_role_times jsonb, p_wait_min numeric, p_wait_who text, p_problem_types jsonb, p_problem_example text, p_documents text, p_tobe text, p_rules text, p_rules_link text, p_opt_client text, p_opt_income text, p_opt_losses text, p_opt_target text, p_opt_deadline text, p_opt_links text, p_units_min integer, p_units_max integer, p_unit_name text) RETURNS integer
    LANGUAGE sql
    AS $$
    INSERT INTO public.requests (
        author_id, kind, kind_module, title,
        contact_name, contact_dept, contact_phone,
        steps, participants, other_part, systems, other_sys,
        freq_n, freq_period, role_times, wait_min, wait_who,
        problem_types, problem_example, documents,
        tobe, rules, rules_link,
        opt_client, opt_income, opt_losses,
        opt_target, opt_deadline, opt_links, units_min, units_max, unit_name
    )
    VALUES (
        p_author_id,
        CASE
            WHEN p_kind IN ('new', 'improve') THEN p_kind
            ELSE NULL
        END,
        p_kind_module,
        p_title,
        p_contact_name,
        p_contact_dept,
        p_contact_phone,
        p_steps,
        p_participants,
        p_other_part,
        p_systems,
        p_other_sys,
        p_freq_n,
        p_freq_period,
        p_role_times,
        p_wait_min,
        p_wait_who,
        p_problem_types,
        p_problem_example,
        p_documents,
        p_tobe,
        p_rules,
        p_rules_link,
        p_opt_client,
        p_opt_income,
        p_opt_losses,
        p_opt_target,
        p_opt_deadline,
        p_opt_links,
		p_units_min, 
		p_units_max, 
		p_unit_name
    )
    RETURNING id;
$$;


--
-- Name: create_session(text, integer, timestamp with time zone); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.create_session(p_token_hash text, p_user_id integer, p_expires_at timestamp with time zone) RETURNS void
    LANGUAGE sql
    AS $$
    INSERT INTO public.sessions (
        token_hash,
        user_id,
        expires_at
    )
    VALUES (
        p_token_hash,
        p_user_id,
        p_expires_at
    );
$$;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: requests; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.requests (
    id integer NOT NULL,
    author_id integer NOT NULL,
    kind character varying(10) NOT NULL,
    kind_module character varying(200),
    title character varying(200) NOT NULL,
    status character varying(20) DEFAULT 'new'::character varying NOT NULL,
    analyst_note text DEFAULT ''::text NOT NULL,
    version integer DEFAULT 1 NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    reviewed_at timestamp with time zone,
    contact_name character varying(100) NOT NULL,
    contact_dept character varying(150) NOT NULL,
    contact_phone character varying(30) NOT NULL,
    steps jsonb DEFAULT '[]'::jsonb NOT NULL,
    participants jsonb DEFAULT '[]'::jsonb NOT NULL,
    other_part character varying(200),
    systems jsonb DEFAULT '[]'::jsonb NOT NULL,
    other_sys character varying(200),
    freq_n integer,
    freq_period character varying(10),
    role_times jsonb DEFAULT '[]'::jsonb NOT NULL,
    wait_min numeric,
    wait_who character varying(20),
    problem_types jsonb DEFAULT '[]'::jsonb NOT NULL,
    problem_example text,
    documents text,
    tobe text,
    rules text,
    rules_link character varying(500),
    opt_client text,
    opt_income character varying(200),
    opt_losses text,
    opt_target character varying(200),
    opt_deadline character varying(200),
    opt_links text,
    bug_where character varying(200),
    bug_steps text,
    bug_expected text,
    bug_actual text,
    bug_when timestamp with time zone,
    bug_severity character varying(10),
    bug_affected character varying(200),
    bug_links text,
    units_min integer,
    units_max integer,
    unit_name text,
    CONSTRAINT bug_required CHECK ((((kind)::text <> 'bug'::text) OR ((COALESCE(btrim((bug_where)::text), ''::text) <> ''::text) AND (COALESCE(btrim(bug_steps), ''::text) <> ''::text) AND (COALESCE(btrim(bug_expected), ''::text) <> ''::text) AND (COALESCE(btrim(bug_actual), ''::text) <> ''::text) AND (bug_when IS NOT NULL) AND (bug_severity IS NOT NULL)))),
    CONSTRAINT lists_are_arrays CHECK (((jsonb_typeof(steps) = 'array'::text) AND (jsonb_typeof(participants) = 'array'::text) AND (jsonb_typeof(systems) = 'array'::text) AND (jsonb_typeof(role_times) = 'array'::text) AND (jsonb_typeof(problem_types) = 'array'::text))),
    CONSTRAINT module_required CHECK ((((kind)::text = 'new'::text) OR (COALESCE(btrim((kind_module)::text), ''::text) <> ''::text))),
    CONSTRAINT process_required CHECK ((((kind)::text = 'bug'::text) OR ((freq_n IS NOT NULL) AND (freq_period IS NOT NULL) AND (wait_min IS NOT NULL) AND (wait_who IS NOT NULL) AND (steps <> '[]'::jsonb) AND (role_times <> '[]'::jsonb) AND ((participants <> '[]'::jsonb) OR (COALESCE(btrim((other_part)::text), ''::text) <> ''::text)) AND ((systems <> '[]'::jsonb) OR (COALESCE(btrim((other_sys)::text), ''::text) <> ''::text)) AND (problem_types <> '[]'::jsonb) AND (COALESCE(btrim(problem_example), ''::text) <> ''::text) AND (COALESCE(btrim(documents), ''::text) <> ''::text) AND (COALESCE(btrim(tobe), ''::text) <> ''::text) AND (COALESCE(btrim(rules), ''::text) <> ''::text)))),
    CONSTRAINT requests_bug_severity_check CHECK (((bug_severity)::text = ANY ((ARRAY['blocker'::character varying, 'major'::character varying, 'minor'::character varying])::text[]))),
    CONSTRAINT requests_contact_dept_check CHECK ((btrim((contact_dept)::text) <> ''::text)),
    CONSTRAINT requests_contact_name_check CHECK ((btrim((contact_name)::text) <> ''::text)),
    CONSTRAINT requests_contact_phone_check CHECK ((btrim((contact_phone)::text) <> ''::text)),
    CONSTRAINT requests_freq_n_check CHECK ((freq_n > 0)),
    CONSTRAINT requests_freq_period_check CHECK (((freq_period)::text = ANY ((ARRAY['day'::character varying, 'week'::character varying, 'month'::character varying, 'year'::character varying])::text[]))),
    CONSTRAINT requests_kind_check CHECK (((kind)::text = ANY ((ARRAY['new'::character varying, 'improve'::character varying, 'bug'::character varying])::text[]))),
    CONSTRAINT requests_status_check CHECK (((status)::text = ANY ((ARRAY['new'::character varying, 'clarify'::character varying, 'work'::character varying, 'done'::character varying, 'rejected'::character varying])::text[]))),
    CONSTRAINT requests_title_check CHECK ((btrim((title)::text) <> ''::text)),
    CONSTRAINT requests_version_check CHECK ((version > 0)),
    CONSTRAINT requests_wait_min_check CHECK ((wait_min >= (0)::numeric)),
    CONSTRAINT requests_wait_who_check CHECK (((wait_who)::text = ANY ((ARRAY['client'::character varying, 'employee'::character varying, 'both'::character varying])::text[])))
);


--
-- Name: find_my_requests(integer); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.find_my_requests(p_author_id integer) RETURNS SETOF public.requests
    LANGUAGE sql STABLE
    AS $$
    SELECT r.*
    FROM public.requests AS r
    WHERE r.author_id = p_author_id
    ORDER BY r.created_at DESC, r.id DESC
    LIMIT 50;
$$;


--
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    id integer NOT NULL,
    login character varying(20) NOT NULL,
    password character varying(255) NOT NULL,
    department text NOT NULL,
    role text NOT NULL,
    last_name text,
    first_name text,
    patronymic text,
    full_name text GENERATED ALWAYS AS (btrim((((COALESCE(last_name, ''::text) || ' '::text) || COALESCE(first_name, ''::text)) ||
CASE
    WHEN (COALESCE(patronymic, ''::text) = ''::text) THEN ''::text
    ELSE (' '::text || patronymic)
END))) STORED,
    CONSTRAINT users_role_check CHECK ((role = ANY (ARRAY['employee'::text, 'analyst'::text])))
);


--
-- Name: find_user_by_login(text); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.find_user_by_login(p_login text) RETURNS SETOF public.users
    LANGUAGE sql STABLE
    AS $$
    SELECT u.* FROM public.users u WHERE u.login = p_login;
$$;


--
-- Name: find_user_by_session(text); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.find_user_by_session(p_token_hash text) RETURNS TABLE(id integer, login text, full_name text, department text, role text)
    LANGUAGE sql STABLE
    AS $$
    SELECT u.id, u.login::text, u.full_name, u.department::text, u.role::text
    FROM public.sessions s
    JOIN public.users u ON u.id = s.user_id
    WHERE s.token_hash = p_token_hash
      AND (s.expires_at IS NULL OR s.expires_at > now());
$$;


--
-- Name: get_request_by_id(integer); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.get_request_by_id(p_id integer) RETURNS SETOF public.requests
    LANGUAGE sql STABLE
    AS $$
    SELECT r.*
	FROM public.requests AS r
	WHERE r.id = p_id;
$$;


--
-- Name: request_attachments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.request_attachments (
    id bigint NOT NULL,
    request_id integer NOT NULL,
    file_name text NOT NULL,
    content_type text NOT NULL,
    content bytea NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT request_attachments_content_type_check CHECK ((content_type = ANY (ARRAY['image/png'::text, 'image/jpeg'::text])))
);


--
-- Name: request_attachments_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.request_attachments ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.request_attachments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: requests_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.requests ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.requests_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: sessions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sessions (
    token_hash text NOT NULL,
    user_id integer NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    expires_at timestamp with time zone,
    CONSTRAINT sessions_check CHECK ((expires_at > created_at))
);


--
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.users ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: request_attachments request_attachments_content_check; Type: CHECK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE public.request_attachments
    ADD CONSTRAINT request_attachments_content_check CHECK (((octet_length(content) >= 1) AND (octet_length(content) <= 2097152))) NOT VALID;


--
-- Name: request_attachments request_attachments_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.request_attachments
    ADD CONSTRAINT request_attachments_pkey PRIMARY KEY (id);


--
-- Name: requests requests_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.requests
    ADD CONSTRAINT requests_pkey PRIMARY KEY (id);


--
-- Name: sessions sessions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sessions
    ADD CONSTRAINT sessions_pkey PRIMARY KEY (token_hash);


--
-- Name: users users_login_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_login_key UNIQUE (login);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: request_attachments_request_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX request_attachments_request_idx ON public.request_attachments USING btree (request_id);


--
-- Name: request_attachments request_attachments_request_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.request_attachments
    ADD CONSTRAINT request_attachments_request_id_fkey FOREIGN KEY (request_id) REFERENCES public.requests(id) ON DELETE CASCADE;


--
-- Name: requests requests_author_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.requests
    ADD CONSTRAINT requests_author_id_fkey FOREIGN KEY (author_id) REFERENCES public.users(id);


--
-- Name: sessions sessions_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sessions
    ADD CONSTRAINT sessions_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict tM10hCdhiUHjPenCi2inLKkZmrh4PqnopKmeQkJuUNpJV8xbA9KkXTdSvnoJCsO

