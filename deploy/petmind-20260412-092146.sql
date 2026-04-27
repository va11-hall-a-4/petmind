--
-- PostgreSQL database dump
--

\restrict AxhAqqiG35cFc2YY27DGvCoKvhzCytyALeE9XbAmdCiKxCRtouuUD9EVDBasFe6

-- Dumped from database version 14.22 (Ubuntu 14.22-0ubuntu0.22.04.1)
-- Dumped by pg_dump version 14.22 (Ubuntu 14.22-0ubuntu0.22.04.1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: chat_messages; Type: TABLE; Schema: public; Owner: petmind
--

CREATE TABLE public.chat_messages (
    id bigint NOT NULL,
    session_id bigint NOT NULL,
    role character varying(10) NOT NULL,
    content text NOT NULL,
    medical_meta jsonb,
    is_converted_to_post boolean DEFAULT false,
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    user_id bigint NOT NULL,
    CONSTRAINT chat_messages_role_check CHECK (((role)::text = ANY ((ARRAY['user'::character varying, 'assistant'::character varying])::text[])))
);


ALTER TABLE public.chat_messages OWNER TO petmind;

--
-- Name: chat_messages_id_seq; Type: SEQUENCE; Schema: public; Owner: petmind
--

CREATE SEQUENCE public.chat_messages_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER TABLE public.chat_messages_id_seq OWNER TO petmind;

--
-- Name: chat_messages_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: petmind
--

ALTER SEQUENCE public.chat_messages_id_seq OWNED BY public.chat_messages.id;


--
-- Name: chat_sessions; Type: TABLE; Schema: public; Owner: petmind
--

CREATE TABLE public.chat_sessions (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    mode character varying(10) NOT NULL,
    title character varying(100),
    message_count integer DEFAULT 0,
    last_message_at timestamp without time zone,
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    update_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chat_sessions_mode_check CHECK (((mode)::text = ANY ((ARRAY['medical'::character varying, 'casual'::character varying])::text[])))
);


ALTER TABLE public.chat_sessions OWNER TO petmind;

--
-- Name: chat_sessions_id_seq; Type: SEQUENCE; Schema: public; Owner: petmind
--

CREATE SEQUENCE public.chat_sessions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER TABLE public.chat_sessions_id_seq OWNER TO petmind;

--
-- Name: chat_sessions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: petmind
--

ALTER SEQUENCE public.chat_sessions_id_seq OWNED BY public.chat_sessions.id;


--
-- Name: comments; Type: TABLE; Schema: public; Owner: petmind
--

CREATE TABLE public.comments (
    id bigint NOT NULL,
    post_id bigint NOT NULL,
    user_id bigint NOT NULL,
    parent_id bigint,
    content text NOT NULL,
    is_deleted boolean DEFAULT false,
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    update_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.comments OWNER TO petmind;

--
-- Name: comments_id_seq; Type: SEQUENCE; Schema: public; Owner: petmind
--

CREATE SEQUENCE public.comments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER TABLE public.comments_id_seq OWNER TO petmind;

--
-- Name: comments_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: petmind
--

ALTER SEQUENCE public.comments_id_seq OWNED BY public.comments.id;


--
-- Name: pets; Type: TABLE; Schema: public; Owner: petmind
--

CREATE TABLE public.pets (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    name character varying(50),
    species character varying(20),
    breed character varying(50),
    age_months integer,
    photo text,
    is_default boolean DEFAULT false,
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    update_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    gender character varying(10)
);


ALTER TABLE public.pets OWNER TO petmind;

--
-- Name: pets_id_seq; Type: SEQUENCE; Schema: public; Owner: petmind
--

CREATE SEQUENCE public.pets_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER TABLE public.pets_id_seq OWNER TO petmind;

--
-- Name: pets_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: petmind
--

ALTER SEQUENCE public.pets_id_seq OWNED BY public.pets.id;


--
-- Name: posts; Type: TABLE; Schema: public; Owner: petmind
--

CREATE TABLE public.posts (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    title character varying(200) NOT NULL,
    content text NOT NULL,
    images jsonb,
    tag character varying(50),
    view_count integer DEFAULT 0,
    is_from_chat boolean DEFAULT false,
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    update_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


ALTER TABLE public.posts OWNER TO petmind;

--
-- Name: posts_id_seq; Type: SEQUENCE; Schema: public; Owner: petmind
--

CREATE SEQUENCE public.posts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER TABLE public.posts_id_seq OWNER TO petmind;

--
-- Name: posts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: petmind
--

ALTER SEQUENCE public.posts_id_seq OWNED BY public.posts.id;


--
-- Name: recognitions; Type: TABLE; Schema: public; Owner: petmind
--

CREATE TABLE public.recognitions (
    id bigint NOT NULL,
    user_id bigint,
    image_url character varying(500) NOT NULL,
    breed character varying(50) NOT NULL,
    species character varying(20),
    confidence numeric(5,2) NOT NULL,
    description text,
    is_low_confidence boolean DEFAULT false,
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.recognitions OWNER TO petmind;

--
-- Name: recognitions_id_seq; Type: SEQUENCE; Schema: public; Owner: petmind
--

CREATE SEQUENCE public.recognitions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER TABLE public.recognitions_id_seq OWNER TO petmind;

--
-- Name: recognitions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: petmind
--

ALTER SEQUENCE public.recognitions_id_seq OWNED BY public.recognitions.id;


--
-- Name: users; Type: TABLE; Schema: public; Owner: petmind
--

CREATE TABLE public.users (
    id bigint NOT NULL,
    phone character varying(20),
    email character varying(100),
    password_hash character varying(255) NOT NULL,
    nickname character varying(50) NOT NULL,
    avatar_url character varying(500),
    last_login_at timestamp without time zone,
    create_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    update_time timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    bio text,
    location character varying(100),
    pet_years integer DEFAULT 0
);


ALTER TABLE public.users OWNER TO petmind;

--
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: petmind
--

CREATE SEQUENCE public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER TABLE public.users_id_seq OWNER TO petmind;

--
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: petmind
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- Name: chat_messages id; Type: DEFAULT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.chat_messages ALTER COLUMN id SET DEFAULT nextval('public.chat_messages_id_seq'::regclass);


--
-- Name: chat_sessions id; Type: DEFAULT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.chat_sessions ALTER COLUMN id SET DEFAULT nextval('public.chat_sessions_id_seq'::regclass);


--
-- Name: comments id; Type: DEFAULT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.comments ALTER COLUMN id SET DEFAULT nextval('public.comments_id_seq'::regclass);


--
-- Name: pets id; Type: DEFAULT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.pets ALTER COLUMN id SET DEFAULT nextval('public.pets_id_seq'::regclass);


--
-- Name: posts id; Type: DEFAULT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.posts ALTER COLUMN id SET DEFAULT nextval('public.posts_id_seq'::regclass);


--
-- Name: recognitions id; Type: DEFAULT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.recognitions ALTER COLUMN id SET DEFAULT nextval('public.recognitions_id_seq'::regclass);


--
-- Name: users id; Type: DEFAULT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- Data for Name: chat_messages; Type: TABLE DATA; Schema: public; Owner: petmind
--

COPY public.chat_messages (id, session_id, role, content, medical_meta, is_converted_to_post, create_time, user_id) FROM stdin;
1	1	user	我家的猫会打英雄联盟	\N	f	2026-04-09 06:56:28.599653	1
2	1	assistant	哇！你的猫猫也太厉害了吧🐱🎮 是不是小爪子在键盘上噼里啪啦地按，还能精准点到技能键呀~快给它颁个“最强猫咪玩家”奖吧😆	\N	f	2026-04-09 06:56:28.614914	1
3	1	user	橘子猫是最可爱的猫咪	\N	f	2026-04-09 07:01:54.985707	1
4	1	assistant	哈哈，完全同意😻 橘子猫那圆乎乎的脸蛋、软乎乎的肚皮，还有看吃的时亮晶晶的眼神，简直就是可爱本身呀~而且它们好像都自带‘干饭魂’，吃着吃着就变成小团团啦，谁能拒绝一只会‘咪咪叫’讨食的小橘子呢~🍊🐈	\N	f	2026-04-09 07:01:54.99361	1
5	2	user	宠物皮肤红肿掉毛	\N	f	2026-04-09 07:07:09.974641	1
6	2	assistant	别太担心啦~宠物皮肤红肿掉毛可能是感染、寄生虫叮咬或过敏引起的。你可以先做好清洁、防抓挠和驱虫，适当补充营养或调节肠胃的保健品或许能帮它恢复~如果症状一直不好、精神食欲变差，记得尽快带它找兽医看看哦~	{"homeCare": ["保持患处清洁干燥，使用宠物专用温和沐浴露清洗（避免刺激皮肤）", "给宠物佩戴伊丽莎白圈，防止抓挠加重损伤", "定期进行体外驱虫，排查并远离潜在过敏原（如更换可疑食物、清洁环境）"], "disclaimer": "本建议仅供参考，不能替代兽医的专业诊断与治疗。若宠物症状持续加重、精神食欲异常或出现其他不适，请及时带往宠物医院就诊。", "medicalLight": "yellow", "possibleCauses": ["皮肤细菌或真菌感染", "寄生虫（如跳蚤、螨虫）叮咬", "食物或环境过敏"], "medicineWarning": "遵医嘱，不可替代兽医", "medicineSuggestions": ["益生菌（调节肠胃，辅助改善免疫相关问题）", "营养膏（补充营养，增强皮肤抵抗力）"]}	f	2026-04-09 07:07:09.980144	1
7	3	user	宠物皮肤红肿掉毛	\N	f	2026-04-09 07:07:39.085198	1
8	3	assistant	别太担心~宠物皮肤红肿掉毛可能和感染、寄生虫或过敏有关。你可以先清洁患处并擦干，给它戴圈防止抓挠，还得定期驱虫、清洁环境减少刺激哦。适当补充含皮肤营养成分的营养膏能帮它恢复~要是症状没好转或者更严重了，记得赶紧带宝贝看兽医，这样才能更精准地解决问题呀~	{"homeCare": ["用温水或宠物专用温和洗护产品清洁患处后擦干，避免使用人用洗护品", "给宠物戴上伊丽莎白圈，防止抓挠舔舐加重症状", "定期驱虫、清洁消毒生活环境，减少过敏原/寄生虫接触"], "disclaimer": "本建议仅供参考，不能替代兽医的专业诊断与治疗。若宠物症状持续加重（如患处扩大、出现溃烂、精神食欲减退等），请及时带其就医。", "medicalLight": "yellow", "possibleCauses": ["皮肤感染（细菌/真菌感染，如猫癣、脓皮症）", "寄生虫感染（跳蚤、螨虫等叮咬引发炎症）", "过敏反应（食物、环境过敏原刺激）"], "medicineWarning": "遵医嘱，不可替代兽医", "medicineSuggestions": ["营养膏（选择含Omega - 3、皮肤营养成分的宠物营养膏，辅助改善皮肤状态）"]}	f	2026-04-09 07:07:39.099511	1
9	4	user	你好	\N	f	2026-04-09 07:07:42.490034	1
10	4	assistant	看到毛孩子不舒服我也很担心。根据描述，这可能是轻微的肠胃不适，建议先观察，如有加重请及时就医。🐾	{"homeCare": ["禁食6-8小时", "提供温水", "注意保暖"], "disclaimer": "本建议仅供参考，不能替代专业兽医诊断", "medicalLight": "yellow", "possibleCauses": ["换粮不适", "轻微肠胃炎", "受凉"], "medicineWarning": "遵医嘱，不可替代兽医", "medicineSuggestions": ["益生菌"]}	f	2026-04-09 07:07:42.497286	1
11	5	user	猫咪不吃东西没精神	\N	f	2026-04-09 07:08:12.923949	1
12	5	assistant	别太着急~猫咪不吃东西没精神可能是肠胃、口腔或应激等原因引起的。先给它创造安静温暖的小环境，检查下口腔有没有溃疡红肿，试试用温热的罐头或营养膏哄它吃点补充体力。如果拒食超过24小时，或者还伴随呕吐、腹泻这些情况，记得尽快带它找兽医看看哦，益生菌可以先帮它调节下肠道菌群，希望小宝贝快点恢复活力呀~	{"homeCare": ["提供安静温暖的环境，避免应激源，观察是否伴随呕吐、腹泻、流涎等异常", "检查口腔有无溃疡、红肿，尝试用温热的猫罐头或营养膏诱导进食，补充能量", "记录拒食时长（超24小时需重视），监测体温（正常38 - 39℃）"], "disclaimer": "本建议仅供参考，猫咪持续拒食、精神萎靡或出现其他严重症状时，请立即联系兽医进一步诊断治疗，避免延误病情。", "medicalLight": "yellow", "possibleCauses": ["肠胃功能紊乱（如消化不良、菌群失调）", "口腔疾病（如溃疡、炎症影响进食）", "应激或环境变化导致食欲精神受影响"], "medicineWarning": "遵医嘱，不可替代兽医", "medicineSuggestions": ["益生菌（调节肠道菌群）", "营养膏（补充体力，无食欲时辅助进食）"]}	f	2026-04-09 07:08:12.929074	1
13	6	user	你讲讲关于猫儿的古诗句吧	\N	f	2026-04-09 07:55:53.74981	1
14	6	assistant	哈哈，关于猫儿的古诗超有趣的😸~ 比如陆游这个“猫奴”写的《赠猫》：**“裹盐迎得小狸奴，尽护山房万卷书。”** 古代迎猫会用盐当“聘礼”哦，小狸奴（对猫的爱称🐱）会乖乖守护书房，不让老鼠啃书呢~ 还有他的《得猫于近村以雪儿名之戏作》：**“溪柴火软蛮毡暖，我与狸奴不出门。”** 下雪天里，和猫儿（雪儿）窝在温暖的毡子旁，宅家撸猫的快乐穿越千年啦~ \n\n黄庭坚也夸猫厉害：**“养得狸奴立战功，将军细柳有家风。一箪未厌鱼餐薄，四壁当令鼠穴空。”** 把猫比作“战功将军”，吃饭不挑还能把老鼠全赶跑，超威风的😼~ \n\n唐伯虎的《画猫图》更有童趣：**“猫竹图中竹隐猫，猫来竹下竹轻摇。猫竹不知竹猫意，竹猫相伴竹猫娇。”** 读着就像看猫和竹子玩捉迷藏，画面感拉满啦🎋~ \n\n这些诗句里的猫儿，有的软萌护主，有的霸气捉鼠，有的和主人相依相伴，是不是都超有烟火气呀🐾~	\N	f	2026-04-09 07:55:53.7591	1
15	7	user	狗狗呕吐拉稀怎么办？	\N	f	2026-04-10 01:33:55.333804	10
16	7	assistant	别太着急~狗狗呕吐拉稀可能是吃坏东西、肠胃感染或受了惊吓哦。先按建议停食停水观察下，之后喂点好消化的食物。可以试试益生菌调理肠胃，腹泻厉害的话短期用蒙脱石散。要是它精神越来越差、一直吐拉不停，一定要赶紧带它看兽医呀，希望小家伙快快好起来！	{"homeCare": ["先暂停喂食和饮水2 - 4小时（避免加重肠胃负担，若呕吐腹泻停止可少量喂温水）", "后续喂食选择易消化的食物（如白煮鸡胸肉、南瓜泥、处方粮等），少量多次", "保持狗狗所处环境温暖、安静，避免再次受刺激"], "disclaimer": "本建议仅供参考，不能替代专业兽医诊断与治疗。若狗狗呕吐拉稀持续不缓解、精神萎靡、拒食、发热或出现血便等症状，需尽快联系兽医。", "medicalLight": "yellow", "possibleCauses": ["饮食不当（如食用变质、刺激性食物或暴饮暴食）", "肠胃感染（细菌、病毒等引起的胃肠道炎症）", "应激反应（环境变化、惊吓等导致肠胃功能紊乱）"], "medicineWarning": "遵医嘱，不可替代兽医", "medicineSuggestions": ["益生菌（调节肠道菌群，改善消化功能）", "蒙脱石散（腹泻严重时可短期使用，吸附肠道毒素和多余水分）"]}	f	2026-04-10 01:33:55.346849	10
17	8	user	,?	\N	f	2026-04-11 05:01:56.793747	1
18	8	assistant	很遗憾你还没有提供宠物的相关症状信息（比如宠物的品种、年龄、是否有呕吐、腹泻、精神不佳、拒食等表现），请你补充这些信息，我会结合情况为你提供对应的非诊断性建议，帮助你更好地照顾宠物~	{"homeCare": [], "disclaimer": "本建议仅供参考，不能替代兽医的专业诊断与治疗，若宠物出现健康问题请及时联系兽医。", "medicalLight": "", "possibleCauses": [], "medicineWarning": "遵医嘱，不可替代兽医", "medicineSuggestions": []}	f	2026-04-11 05:01:56.880699	1
19	8	user	黑死病怎么办	\N	f	2026-04-11 05:02:48.294948	1
20	8	assistant	黑死病（鼠疫）是烈性传染病，会严重威胁宠物生命且可能传染给人类，情况十分紧急！请你立刻严格隔离宠物、做好自身防护，千万不要犹豫，马上联系兽医或当地防疫部门送医，遵循专业指导处理，这是保护你和宠物安全的关键~	{"homeCare": ["立即严格隔离宠物，避免与人和其他动物接触，防止疾病扩散", "佩戴防护装备（手套、口罩），避免直接接触宠物分泌物、排泄物", "尽快联系兽医或当地防疫部门，按专业要求送医"], "disclaimer": "本建议仅供参考，黑死病（鼠疫）为烈性传染病，情况危急，需立即联系兽医或防疫部门并遵循专业指导，以保障宠物及人员健康安全", "medicalLight": "red", "possibleCauses": ["鼠疫杆菌感染（可能接触患病啮齿类动物等感染源）", "接触或特定条件下的飞沫/接触传播"], "medicineWarning": "遵医嘱，不可替代兽医，黑死病（鼠疫）需专业医疗团队处理，切勿自行处置", "medicineSuggestions": ["不可自行用药，需由专业兽医结合诊断开展针对性治疗（黑死病为烈性传染病，需专业医疗干预）"]}	f	2026-04-11 05:02:48.300801	1
\.


--
-- Data for Name: chat_sessions; Type: TABLE DATA; Schema: public; Owner: petmind
--

COPY public.chat_sessions (id, user_id, mode, title, message_count, last_message_at, create_time, update_time) FROM stdin;
1	1	casual	我家的猫会打英雄联盟	4	2026-04-09 07:01:54.999256	2026-04-09 06:56:24.306614	2026-04-09 07:01:54.999271
2	1	medical	宠物皮肤红肿掉毛	2	2026-04-09 07:07:09.984245	2026-04-09 07:06:41.108987	2026-04-09 07:07:09.984714
3	1	medical	宠物皮肤红肿掉毛	2	2026-04-09 07:07:39.109642	2026-04-09 07:07:02.289376	2026-04-09 07:07:39.109652
4	1	medical	你好	2	2026-04-09 07:07:42.502422	2026-04-09 07:07:39.3324	2026-04-09 07:07:42.502431
5	1	medical	猫咪不吃东西没精神	2	2026-04-09 07:08:12.931503	2026-04-09 07:07:58.40144	2026-04-09 07:08:12.931507
6	1	casual	你讲讲关于猫儿的古诗句吧	2	2026-04-09 07:55:53.761708	2026-04-09 07:55:31.173009	2026-04-09 07:55:53.761719
7	10	medical	狗狗呕吐拉稀怎么办？	2	2026-04-10 01:33:55.355891	2026-04-10 01:33:41.59303	2026-04-10 01:33:55.355902
8	1	medical	,?	4	2026-04-11 05:02:48.304932	2026-04-11 05:01:49.720068	2026-04-11 05:02:48.304943
\.


--
-- Data for Name: comments; Type: TABLE DATA; Schema: public; Owner: petmind
--

COPY public.comments (id, post_id, user_id, parent_id, content, is_deleted, create_time, update_time) FROM stdin;
\.


--
-- Data for Name: pets; Type: TABLE DATA; Schema: public; Owner: petmind
--

COPY public.pets (id, user_id, name, species, breed, age_months, photo, is_default, create_time, update_time, gender) FROM stdin;
1	1	橘子猫	cat	中华田园猫	5	https://petmind-dev.oss-cn-beijing.aliyuncs.com/pets/b5ced9d7-9f6f-4115-82a6-c81080ea6daa.jpg	t	2026-04-09 06:17:27.83542	2026-04-09 06:17:27.83542	female
\.


--
-- Data for Name: posts; Type: TABLE DATA; Schema: public; Owner: petmind
--

COPY public.posts (id, user_id, title, content, images, tag, view_count, is_from_chat, create_time, update_time) FROM stdin;
2	1	最可爱的猫咪	易猫强	["https://petmind-dev.oss-cn-beijing.aliyuncs.com/posts/777921ec-ab61-425d-b55b-b259d926f7a2.jpg"]	daily	6	f	2026-04-10 01:09:44.873682	2026-04-10 01:09:44.873691
1	4	好可爱的金毛	测试一	["https://petmind-dev.oss-cn-beijing.aliyuncs.com/posts/c4e2510b-7a16-4e18-9ded-e7fa0d47414c.png"]	daily	4	f	2026-04-09 06:37:17.741979	2026-04-09 06:37:17.741995
\.


--
-- Data for Name: recognitions; Type: TABLE DATA; Schema: public; Owner: petmind
--

COPY public.recognitions (id, user_id, image_url, breed, species, confidence, description, is_low_confidence, create_time) FROM stdin;
1	1	https://petmind-dev.oss-cn-beijing.aliyuncs.com/recognitions/24c1970f-e406-4f42-a3b6-010aeb93d241.jpg	中华田园猫（橘猫）	cat	80.00	橘白相间毛色，黄眼竖耳，神态警觉，具中华田园猫（橘猫）典型特征，为常见家猫品种。	f	2026-04-09 06:14:15.772915
2	1	https://petmind-dev.oss-cn-beijing.aliyuncs.com/recognitions/ace1caf1-d543-4702-b6de-44d6b9675606.jpg	未知品种	other	0.00	图片中无可见宠物，仅显示一位背着黑色背包、穿黑衣的人在户外环境中。	t	2026-04-10 09:50:56.753613
3	1	https://petmind-dev.oss-cn-beijing.aliyuncs.com/recognitions/6b09e45c-c58e-4414-9584-dc0b84f4d26f.jpg	未知品种	other	0.00	图片中未显示宠物，无法判断其品种。	t	2026-04-10 09:52:29.07388
\.


--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: petmind
--

COPY public.users (id, phone, email, password_hash, nickname, avatar_url, last_login_at, create_time, update_time, bio, location, pet_years) FROM stdin;
2	13900001234	\N	$2a$12$014w9QxcVQoCY3Txz3H2uexmpfaaXVFF9MWNl5gg0mBJ5kWAlWk.C	codex-test	\N	\N	2026-04-09 05:33:35.492568	2026-04-09 05:33:35.492568	\N	\N	0
3	15315464968	\N	$2a$12$x2UwQthPrDH3YAflIgfS4uRZZAFlfPFTU/6WcSNfqnmM8OJSYAffS	说话	\N	\N	2026-04-09 06:31:36.209133	2026-04-09 06:31:36.209133	\N	\N	0
4	15802774045	\N	$2a$12$jwcFxE.Cr296Zu5r3O.xTeoR/CEHQQ/mYQd8I.MWjuFcPR0dKaPAi	asd	\N	\N	2026-04-09 06:33:06.091067	2026-04-09 06:33:06.091067	\N	\N	0
6	13887765094	\N	$2a$12$5LFDyY60ZrmjczzuHHwXTe0TAO0sVDq9X3icnMlSXVkzp/gP4UO2.	测试用户	\N	2026-04-09 07:24:35.27073	2026-04-09 07:24:33.493131	2026-04-09 07:24:33.493131	\N	\N	0
7	13900000001	\N	$2a$12$Nxo87/SPTHrxqz7znFN1ROcrAZppVTWhDypm9/11cuFLyqZxTKHXm	codextest	\N	\N	2026-04-09 15:43:23.222025	2026-04-09 15:43:23.222025	\N	\N	0
8	13900000002	\N	$2a$12$XKrHEqQcvuqMuGNBlZyRve2n.Ed8wx4EAEMg7tUfSwBsCUePbejjO	codextest2	\N	2026-04-09 15:45:44.407207	2026-04-09 15:45:23.124075	2026-04-09 15:45:23.124075	\N	\N	0
9	17740539089	\N	$2a$12$hnobm/glDUL9ULxE5HAS8O8FB9O7CudQMy18UChNJyLErkM/yZNzG	欣怡	\N	2026-04-10 01:12:07.238973	2026-04-10 01:11:59.16275	2026-04-10 01:11:59.16275	\N	\N	0
10	19901553738	\N	$2a$12$ceNNXZuiophWGil29q9.dewSIiSzM7RGLUryM2H/VCH5e3tjVFFsi	qsqs	\N	2026-04-10 01:33:34.159535	2026-04-10 01:33:28.657966	2026-04-10 01:33:28.657966	\N	\N	0
1	18120263859	\N	$2a$12$F71aruceOGdhN73oAgcPR.79W1UzhYB8ez0scCpARaLWCxK580.3u	neko	https://petmind-dev.oss-cn-beijing.aliyuncs.com/avatars/dde12c4a-da6b-4203-9c87-36e14a42f947.png	2026-04-10 09:46:33.022567	2026-04-09 05:20:08.507474	2026-04-09 05:20:08.507474	我是arch	武汉	4
5	19571089603	\N	$2a$12$l7RBp.hD6M3ch5J1SLcm7.S1LURTyGs8FNBDCl4W2CxCUnU8kWwoq	shark	\N	2026-04-12 04:19:52.606755	2026-04-09 07:09:21.963441	2026-04-09 07:09:21.963441	\N	\N	0
\.


--
-- Name: chat_messages_id_seq; Type: SEQUENCE SET; Schema: public; Owner: petmind
--

SELECT pg_catalog.setval('public.chat_messages_id_seq', 20, true);


--
-- Name: chat_sessions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: petmind
--

SELECT pg_catalog.setval('public.chat_sessions_id_seq', 8, true);


--
-- Name: comments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: petmind
--

SELECT pg_catalog.setval('public.comments_id_seq', 1, false);


--
-- Name: pets_id_seq; Type: SEQUENCE SET; Schema: public; Owner: petmind
--

SELECT pg_catalog.setval('public.pets_id_seq', 1, true);


--
-- Name: posts_id_seq; Type: SEQUENCE SET; Schema: public; Owner: petmind
--

SELECT pg_catalog.setval('public.posts_id_seq', 2, true);


--
-- Name: recognitions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: petmind
--

SELECT pg_catalog.setval('public.recognitions_id_seq', 3, true);


--
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: petmind
--

SELECT pg_catalog.setval('public.users_id_seq', 10, true);


--
-- Name: chat_messages chat_messages_pkey; Type: CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.chat_messages
    ADD CONSTRAINT chat_messages_pkey PRIMARY KEY (id);


--
-- Name: chat_sessions chat_sessions_pkey; Type: CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.chat_sessions
    ADD CONSTRAINT chat_sessions_pkey PRIMARY KEY (id);


--
-- Name: comments comments_pkey; Type: CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT comments_pkey PRIMARY KEY (id);


--
-- Name: pets pets_pkey; Type: CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.pets
    ADD CONSTRAINT pets_pkey PRIMARY KEY (id);


--
-- Name: posts posts_pkey; Type: CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.posts
    ADD CONSTRAINT posts_pkey PRIMARY KEY (id);


--
-- Name: recognitions recognitions_pkey; Type: CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.recognitions
    ADD CONSTRAINT recognitions_pkey PRIMARY KEY (id);


--
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- Name: users users_phone_key; Type: CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_phone_key UNIQUE (phone);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: idx_chat_messages_session_id; Type: INDEX; Schema: public; Owner: petmind
--

CREATE INDEX idx_chat_messages_session_id ON public.chat_messages USING btree (session_id);


--
-- Name: idx_chat_messages_user_id; Type: INDEX; Schema: public; Owner: petmind
--

CREATE INDEX idx_chat_messages_user_id ON public.chat_messages USING btree (user_id);


--
-- Name: idx_chat_sessions_user_id; Type: INDEX; Schema: public; Owner: petmind
--

CREATE INDEX idx_chat_sessions_user_id ON public.chat_sessions USING btree (user_id);


--
-- Name: idx_comments_post_id; Type: INDEX; Schema: public; Owner: petmind
--

CREATE INDEX idx_comments_post_id ON public.comments USING btree (post_id);


--
-- Name: idx_comments_user_id; Type: INDEX; Schema: public; Owner: petmind
--

CREATE INDEX idx_comments_user_id ON public.comments USING btree (user_id);


--
-- Name: idx_pets_user_id; Type: INDEX; Schema: public; Owner: petmind
--

CREATE INDEX idx_pets_user_id ON public.pets USING btree (user_id);


--
-- Name: idx_posts_tag; Type: INDEX; Schema: public; Owner: petmind
--

CREATE INDEX idx_posts_tag ON public.posts USING btree (tag);


--
-- Name: idx_posts_user_id; Type: INDEX; Schema: public; Owner: petmind
--

CREATE INDEX idx_posts_user_id ON public.posts USING btree (user_id);


--
-- Name: idx_recognitions_user_id; Type: INDEX; Schema: public; Owner: petmind
--

CREATE INDEX idx_recognitions_user_id ON public.recognitions USING btree (user_id);


--
-- Name: idx_users_email; Type: INDEX; Schema: public; Owner: petmind
--

CREATE INDEX idx_users_email ON public.users USING btree (email);


--
-- Name: idx_users_phone; Type: INDEX; Schema: public; Owner: petmind
--

CREATE INDEX idx_users_phone ON public.users USING btree (phone);


--
-- Name: chat_messages chat_messages_session_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.chat_messages
    ADD CONSTRAINT chat_messages_session_id_fkey FOREIGN KEY (session_id) REFERENCES public.chat_sessions(id) ON DELETE CASCADE;


--
-- Name: chat_messages chat_messages_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.chat_messages
    ADD CONSTRAINT chat_messages_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: chat_sessions chat_sessions_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.chat_sessions
    ADD CONSTRAINT chat_sessions_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: comments comments_parent_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT comments_parent_id_fkey FOREIGN KEY (parent_id) REFERENCES public.comments(id) ON DELETE CASCADE;


--
-- Name: comments comments_post_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT comments_post_id_fkey FOREIGN KEY (post_id) REFERENCES public.posts(id) ON DELETE CASCADE;


--
-- Name: comments comments_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT comments_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: pets pets_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.pets
    ADD CONSTRAINT pets_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: posts posts_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.posts
    ADD CONSTRAINT posts_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: recognitions recognitions_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: petmind
--

ALTER TABLE ONLY public.recognitions
    ADD CONSTRAINT recognitions_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE SET NULL;


--
-- PostgreSQL database dump complete
--

\unrestrict AxhAqqiG35cFc2YY27DGvCoKvhzCytyALeE9XbAmdCiKxCRtouuUD9EVDBasFe6

