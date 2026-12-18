-- liquibase formatted sql
-- changeset finance:001-baseline author:subq
-- comment: Baseline finance schema (users, accounts, categories, category_rules, transactions) as the entities expect it
CREATE TABLE public.accounts (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    name character varying(100) NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    balance numeric(19,2) NOT NULL,
    currency character varying(3) NOT NULL,
    iban character varying(34) NOT NULL,
    status character varying(20) NOT NULL,
    type character varying(20) NOT NULL,
    CONSTRAINT accounts_type_check CHECK (((type)::text = ANY ((ARRAY['BANK_ACCOUNT'::character varying, 'CREDIT_CARD'::character varying, 'CASH'::character varying, 'SAVINGS'::character varying, 'INVESTMENT'::character varying])::text[])))
);
CREATE SEQUENCE public.accounts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.accounts_id_seq OWNED BY public.accounts.id;
CREATE TABLE public.categories (
    id bigint NOT NULL,
    name character varying(100) NOT NULL,
    color character varying(7) NOT NULL,
    "order" integer DEFAULT 0 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);
CREATE SEQUENCE public.categories_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.categories_id_seq OWNED BY public.categories.id;
CREATE TABLE public.category_rules (
    id bigint NOT NULL,
    category_id bigint NOT NULL,
    pattern character varying(255) NOT NULL,
    "order" integer DEFAULT 0 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);
CREATE SEQUENCE public.category_rules_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.category_rules_id_seq OWNED BY public.category_rules.id;
CREATE TABLE public.transactions (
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
CREATE SEQUENCE public.transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.transactions_id_seq OWNED BY public.transactions.id;
CREATE TABLE public.users (
    id bigint NOT NULL,
    email character varying(255) NOT NULL,
    password_hash character varying(255) NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);
CREATE SEQUENCE public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;
ALTER TABLE ONLY public.accounts ALTER COLUMN id SET DEFAULT nextval('public.accounts_id_seq'::regclass);
ALTER TABLE ONLY public.categories ALTER COLUMN id SET DEFAULT nextval('public.categories_id_seq'::regclass);
ALTER TABLE ONLY public.category_rules ALTER COLUMN id SET DEFAULT nextval('public.category_rules_id_seq'::regclass);
ALTER TABLE ONLY public.transactions ALTER COLUMN id SET DEFAULT nextval('public.transactions_id_seq'::regclass);
ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);
ALTER TABLE ONLY public.accounts
    ADD CONSTRAINT accounts_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.categories
    ADD CONSTRAINT categories_name_key UNIQUE (name);
ALTER TABLE ONLY public.categories
    ADD CONSTRAINT categories_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.category_rules
    ADD CONSTRAINT category_rules_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT transactions_pkey PRIMARY KEY (id);
ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT transactions_tx_id_key UNIQUE (tx_id);
ALTER TABLE ONLY public.accounts
    ADD CONSTRAINT uc_accounts_user_iban UNIQUE (user_id, iban);
ALTER TABLE ONLY public.accounts
    ADD CONSTRAINT uc_accounts_user_name UNIQUE (user_id, name);
ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT uc_transactions_account_tx_id UNIQUE (account_id, tx_id);
ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);
ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);
CREATE INDEX idx_accounts_status ON public.accounts USING btree (status);
CREATE INDEX idx_accounts_type ON public.accounts USING btree (type);
CREATE INDEX idx_accounts_user_id ON public.accounts USING btree (user_id);
CREATE INDEX idx_categories_order ON public.categories USING btree ("order");
CREATE INDEX idx_category_rules_category_id ON public.category_rules USING btree (category_id);
CREATE INDEX idx_category_rules_order ON public.category_rules USING btree ("order");
CREATE INDEX idx_transactions_account_date ON public.transactions USING btree (account_id, tx_date);
CREATE INDEX idx_transactions_account_id ON public.transactions USING btree (account_id);
CREATE INDEX idx_transactions_category_id ON public.transactions USING btree (category_id);
CREATE INDEX idx_transactions_counterparty ON public.transactions USING btree (counterparty);
CREATE INDEX idx_transactions_date ON public.transactions USING btree (date);
CREATE INDEX idx_transactions_tx_id ON public.transactions USING btree (tx_id);
CREATE INDEX idx_users_email ON public.users USING btree (email);
ALTER TABLE ONLY public.accounts
    ADD CONSTRAINT fk_accounts_user_id FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;
ALTER TABLE ONLY public.category_rules
    ADD CONSTRAINT fk_category_rules_category_id FOREIGN KEY (category_id) REFERENCES public.categories(id) ON DELETE CASCADE;
ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT fk_transactions_account_id FOREIGN KEY (account_id) REFERENCES public.accounts(id) ON DELETE CASCADE;
ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT fk_transactions_category_id FOREIGN KEY (category_id) REFERENCES public.categories(id) ON DELETE SET NULL;
