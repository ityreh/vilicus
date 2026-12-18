-- liquibase formatted sql
-- changeset finance:001-baseline author:subq
-- comment: Baseline finance schema (accounts, categories, rules, transactions) owned by the finance module
CREATE TABLE public.finance_account (
    id bigint NOT NULL,
    owner_member_id bigint NOT NULL,
    shared boolean DEFAULT FALSE NOT NULL,
    name character varying(100) NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    balance numeric(19,2) NOT NULL,
    currency character varying(3) NOT NULL,
    iban character varying(34) NOT NULL,
    status character varying(20) NOT NULL,
    type character varying(20) NOT NULL,
    CONSTRAINT finance_account_type_check CHECK (((type)::text = ANY ((ARRAY['BANK_ACCOUNT'::character varying, 'CREDIT_CARD'::character varying, 'CASH'::character varying, 'SAVINGS'::character varying, 'INVESTMENT'::character varying])::text[])))
);
CREATE SEQUENCE public.finance_account_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.finance_account_id_seq OWNED BY public.finance_account.id;
CREATE TABLE public.finance_category (
    id bigint NOT NULL,
    name character varying(100) NOT NULL,
    color character varying(7) NOT NULL,
    "order" integer DEFAULT 0 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);
CREATE SEQUENCE public.finance_category_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.finance_category_id_seq OWNED BY public.finance_category.id;
CREATE TABLE public.finance_category_rule (
    id bigint NOT NULL,
    category_id bigint NOT NULL,
    pattern character varying(255) NOT NULL,
    "order" integer DEFAULT 0 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);
CREATE SEQUENCE public.finance_category_rule_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.finance_category_rule_id_seq OWNED BY public.finance_category_rule.id;
CREATE TABLE public.finance_transaction (
    id bigint NOT NULL,
    account_id bigint NOT NULL,
    date date NOT NULL,
    amount numeric(19,2) NOT NULL,
    description character varying(500),
    category_id bigint,
    tx_id character varying(50),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    balance numeric(19,2),
    counterparty character varying(100),
    direction character varying(10) NOT NULL,
    import_source character varying(50),
    notes character varying(500),
    reference character varying(200),
    status character varying(20) NOT NULL,
    tx_date date NOT NULL
);
CREATE SEQUENCE public.finance_transaction_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.finance_transaction_id_seq OWNED BY public.finance_transaction.id;
ALTER TABLE ONLY public.finance_account ALTER COLUMN id SET DEFAULT nextval('public.finance_account_id_seq'::regclass);
ALTER TABLE ONLY public.finance_category ALTER COLUMN id SET DEFAULT nextval('public.finance_category_id_seq'::regclass);
ALTER TABLE ONLY public.finance_category_rule ALTER COLUMN id SET DEFAULT nextval('public.finance_category_rule_id_seq'::regclass);
ALTER TABLE ONLY public.finance_transaction ALTER COLUMN id SET DEFAULT nextval('public.finance_transaction_id_seq'::regclass);
ALTER TABLE ONLY public.finance_account
    ADD CONSTRAINT finance_account_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.finance_category
    ADD CONSTRAINT finance_category_name_key UNIQUE (name);
ALTER TABLE ONLY public.finance_category
    ADD CONSTRAINT finance_category_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.finance_category_rule
    ADD CONSTRAINT finance_category_rule_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.finance_transaction
    ADD CONSTRAINT finance_transaction_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.finance_transaction
    ADD CONSTRAINT finance_transaction_tx_id_key UNIQUE (tx_id);
ALTER TABLE ONLY public.finance_account
    ADD CONSTRAINT uc_finance_account_owner_iban UNIQUE (owner_member_id, iban);
ALTER TABLE ONLY public.finance_account
    ADD CONSTRAINT uc_finance_account_owner_name UNIQUE (owner_member_id, name);
ALTER TABLE ONLY public.finance_transaction
    ADD CONSTRAINT uc_finance_transaction_account_tx_id UNIQUE (account_id, tx_id);
CREATE INDEX idx_finance_account_owner ON public.finance_account USING btree (owner_member_id);
CREATE INDEX idx_finance_account_status ON public.finance_account USING btree (status);
CREATE INDEX idx_finance_account_type ON public.finance_account USING btree (type);
CREATE INDEX idx_finance_category_order ON public.finance_category USING btree ("order");
CREATE INDEX idx_finance_category_rule_category_id ON public.finance_category_rule USING btree (category_id);
CREATE INDEX idx_finance_category_rule_order ON public.finance_category_rule USING btree ("order");
CREATE INDEX idx_finance_transaction_account_date ON public.finance_transaction USING btree (account_id, tx_date);
CREATE INDEX idx_finance_transaction_account_id ON public.finance_transaction USING btree (account_id);
CREATE INDEX idx_finance_transaction_category_id ON public.finance_transaction USING btree (category_id);
CREATE INDEX idx_finance_transaction_counterparty ON public.finance_transaction USING btree (counterparty);
CREATE INDEX idx_finance_transaction_date ON public.finance_transaction USING btree (date);
CREATE INDEX idx_finance_transaction_tx_id ON public.finance_transaction USING btree (tx_id);
ALTER TABLE ONLY public.finance_category_rule
    ADD CONSTRAINT fk_finance_category_rule_category_id FOREIGN KEY (category_id) REFERENCES public.finance_category(id) ON DELETE CASCADE;
ALTER TABLE ONLY public.finance_transaction
    ADD CONSTRAINT fk_finance_transaction_account_id FOREIGN KEY (account_id) REFERENCES public.finance_account(id) ON DELETE CASCADE;
ALTER TABLE ONLY public.finance_transaction
    ADD CONSTRAINT fk_finance_transaction_category_id FOREIGN KEY (category_id) REFERENCES public.finance_category(id) ON DELETE SET NULL;
