import java.util.ArrayList;

public class Catalog {

    private ArrayList<ClothingItem> items;

    public Catalog() {
        items = new ArrayList<>();

        // ==================== 상의 ====================
        add("검정 반팔 티셔츠", ClothingConstants.CATEGORY_TOP, "검정", ClothingConstants.THICKNESS_THIN, "캐주얼 / 미니멀", "black_tshirt.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_REGULAR, false);
        add("흰색 셔츠", ClothingConstants.CATEGORY_TOP, "흰색", ClothingConstants.THICKNESS_THIN, "미니멀 / 댄디 / 포멀", "white_shirt.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_REGULAR, false);
        add("네이비 니트", ClothingConstants.CATEGORY_TOP, "네이비", ClothingConstants.THICKNESS_MEDIUM, "미니멀 / 댄디", "navy_knit.png", "가을 / 겨울", ClothingConstants.MATERIAL_KNIT, ClothingConstants.FIT_REGULAR, false);
        add("흰색 기본 반팔 티셔츠", ClothingConstants.CATEGORY_TOP, "흰색", ClothingConstants.THICKNESS_THIN, "캐주얼 / 미니멀", "white_tshirt.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_REGULAR, false);
        add("검정 프린팅 반팔 티셔츠", ClothingConstants.CATEGORY_TOP, "검정", ClothingConstants.THICKNESS_THIN, "스트릿 / 캐주얼", "black_graphic_tshirt.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_REGULAR, false);
        add("회색 오버핏 후드티", ClothingConstants.CATEGORY_TOP, "회색", ClothingConstants.THICKNESS_THICK, "스트릿 / 캐주얼", "gray_oversized_hoodie.png", "봄 / 가을 / 겨울", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_OVERSIZED, false);
        add("하늘색 오버핏 셔츠", ClothingConstants.CATEGORY_TOP, "하늘색", ClothingConstants.THICKNESS_THIN, "댄디 / 미니멀", "skyblue_oversized_shirt.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_OVERSIZED, false);
        add("베이지 케이블 니트", ClothingConstants.CATEGORY_TOP, "베이지", ClothingConstants.THICKNESS_MEDIUM, "댄디 / 미니멀", "beige_cable_knit.png", "가을 / 겨울", ClothingConstants.MATERIAL_KNIT, ClothingConstants.FIT_REGULAR, false);
        add("브라운 브이넥 가디건", ClothingConstants.CATEGORY_TOP, "브라운", ClothingConstants.THICKNESS_MEDIUM, "댄디 / 미니멀", "brown_vneck_cardigan.png", "봄 / 가을", ClothingConstants.MATERIAL_KNIT, ClothingConstants.FIT_REGULAR, false);
        add("네이비 더블 브레스티드 블레이저", ClothingConstants.CATEGORY_TOP, "네이비", ClothingConstants.THICKNESS_MEDIUM, "포멀 / 댄디", "navy_double_breasted_blazer.png", "봄 / 가을 / 겨울", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_REGULAR, false);
        add("카키 바람막이 재킷", ClothingConstants.CATEGORY_TOP, "카키", ClothingConstants.THICKNESS_THIN, "스포티 / 스트릿", "khaki_windbreaker_jacket.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_NYLON, ClothingConstants.FIT_REGULAR, true);
        add("버건디 하프집업 니트", ClothingConstants.CATEGORY_TOP, "버건디", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 댄디", "burgundy_halfzip_knit.png", "가을 / 겨울", ClothingConstants.MATERIAL_KNIT, ClothingConstants.FIT_REGULAR, false);
        add("아이보리 하이넥 집업 재킷", ClothingConstants.CATEGORY_TOP, "아이보리", ClothingConstants.THICKNESS_MEDIUM, "미니멀 / 스포티", "ivory_highneck_zip_jacket.png", "봄 / 가을", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_REGULAR, false);
        add("중청 데님 트러커 재킷", ClothingConstants.CATEGORY_TOP, "중청", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 스트릿", "blue_denim_trucker_jacket.png", "봄 / 가을", ClothingConstants.MATERIAL_DENIM, ClothingConstants.FIT_REGULAR, false);
        add("검정 레더 바이커 재킷", ClothingConstants.CATEGORY_TOP, "검정", ClothingConstants.THICKNESS_THICK, "스트릿 / 캐주얼", "black_leather_biker_jacket.png", "봄 / 가을 / 겨울", ClothingConstants.MATERIAL_LEATHER, ClothingConstants.FIT_REGULAR, false);
        add("오렌지 오버핏 스웨트셔츠", ClothingConstants.CATEGORY_TOP, "오렌지", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 스트릿", "orange_oversized_sweatshirt.png", "봄 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_OVERSIZED, false);
        add("보라색 럭비 카라 스웨트셔츠", ClothingConstants.CATEGORY_TOP, "보라색", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 스트릿 / 댄디", "purple_rugby_collar_sweatshirt.png", "봄 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_REGULAR, false);
        add("올리브 그린 퀼팅 재킷", ClothingConstants.CATEGORY_TOP, "올리브", ClothingConstants.THICKNESS_THICK, "캐주얼 / 미니멀", "olive_quilted_jacket.png", "가을 / 겨울", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_REGULAR, false);
        add("검정 롱패딩", ClothingConstants.CATEGORY_TOP, "검정", ClothingConstants.THICKNESS_VERY_THICK, "스포티 / 캐주얼", "black_long_puffer.png", ClothingConstants.SEASON_WINTER, ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_OVERSIZED, false);
        add("크림색 터틀넥 니트", ClothingConstants.CATEGORY_TOP, "크림", ClothingConstants.THICKNESS_MEDIUM, "미니멀 / 댄디", "cream_turtleneck_knit.png", "가을 / 겨울", ClothingConstants.MATERIAL_KNIT, ClothingConstants.FIT_REGULAR, false);
        add("레드·블랙 체크 플란넬 셔츠", ClothingConstants.CATEGORY_TOP, "레드·블랙", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 스트릿", "red_black_check_flannel_shirt.png", "봄 / 가을 / 겨울", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_REGULAR, false);
        add("검정 오버핏 후드 집업", ClothingConstants.CATEGORY_TOP, "검정", ClothingConstants.THICKNESS_THICK, "스트릿 / 캐주얼 / 스포티", "black_oversized_zipup_hoodie.png", "봄 / 가을 / 겨울", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_OVERSIZED, false);
        add("회색 오버핏 후드 집업", ClothingConstants.CATEGORY_TOP, "회색", ClothingConstants.THICKNESS_THICK, "스트릿 / 캐주얼 / 스포티", "gray_oversized_zipup_hoodie.png", "봄 / 가을 / 겨울", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_OVERSIZED, false);
        add("버건디 오버핏 브이넥 가디건", ClothingConstants.CATEGORY_TOP, "버건디", ClothingConstants.THICKNESS_MEDIUM, "댄디 / 미니멀 / 캐주얼", "burgundy_oversized_vneck_cardigan.png", "봄 / 가을", ClothingConstants.MATERIAL_KNIT, ClothingConstants.FIT_OVERSIZED, false);
        add("블랙·크림 오버핏 바시티 재킷", ClothingConstants.CATEGORY_TOP, "블랙·크림", ClothingConstants.THICKNESS_THICK, "스트릿 / 캐주얼 / 스포티", "black_cream_oversized_varsity_jacket.png", "봄 / 가을 / 겨울", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_OVERSIZED, false);

        // 추가 여름 상의
        add("검정 메시 니트 반팔 셔츠", ClothingConstants.CATEGORY_TOP, "검정", ClothingConstants.THICKNESS_THIN, "미니멀 / 스트릿 / 댄디", "black_mesh_knit_short_sleeve_shirt.png", "봄 / 여름", ClothingConstants.MATERIAL_MESH, ClothingConstants.FIT_REGULAR, false);
        add("차콜 골지 니트 민소매", ClothingConstants.CATEGORY_TOP, "차콜", ClothingConstants.THICKNESS_THIN, "미니멀 / 스트릿", "charcoal_ribbed_knit_sleeveless_top.png", ClothingConstants.SEASON_SUMMER, ClothingConstants.MATERIAL_KNIT, ClothingConstants.FIT_SLIM, false);
        add("코발트 블루 오버핏 반팔 셔츠", ClothingConstants.CATEGORY_TOP, "코발트 블루", ClothingConstants.THICKNESS_THIN, "캐주얼 / 스트릿 / 미니멀", "cobalt_blue_oversized_short_sleeve_shirt.png", "봄 / 여름", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_OVERSIZED, false);
        add("크림 시어 니트 반팔 가디건", ClothingConstants.CATEGORY_TOP, "크림", ClothingConstants.THICKNESS_THIN, "미니멀 / 댄디", "cream_sheer_knit_short_sleeve_cardigan.png", "봄 / 여름", ClothingConstants.MATERIAL_KNIT, ClothingConstants.FIT_REGULAR, false);
        add("다크 레드 레이싱 집업 반팔 셔츠", ClothingConstants.CATEGORY_TOP, "다크 레드", ClothingConstants.THICKNESS_THIN, "스트릿 / 스포티", "dark_red_racing_zip_short_sleeve_shirt.png", "봄 / 여름", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_REGULAR, false);
        add("딥 네이비 드레이프 반팔 셔츠", ClothingConstants.CATEGORY_TOP, "딥 네이비", ClothingConstants.THICKNESS_THIN, "미니멀 / 댄디", "deep_navy_drape_short_sleeve_shirt.png", "봄 / 여름", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_REGULAR, false);
        add("아이보리 오픈워크 니트 폴로", ClothingConstants.CATEGORY_TOP, "아이보리", ClothingConstants.THICKNESS_THIN, "미니멀 / 댄디", "ivory_openwork_knit_polo.png", "봄 / 여름", ClothingConstants.MATERIAL_KNIT, ClothingConstants.FIT_REGULAR, false);
        add("라이트 토프 린넨 반팔 블레이저", ClothingConstants.CATEGORY_TOP, "라이트 토프", ClothingConstants.THICKNESS_THIN, "댄디 / 포멀 / 미니멀", "light_taupe_linen_short_sleeve_blazer.png", "봄 / 여름", ClothingConstants.MATERIAL_LINEN, ClothingConstants.FIT_REGULAR, false);
        add("네이비 시어서커 스트라이프 반팔 셔츠", ClothingConstants.CATEGORY_TOP, "네이비", ClothingConstants.THICKNESS_THIN, "댄디 / 미니멀 / 캐주얼", "navy_seersucker_stripe_short_sleeve_shirt.png", "봄 / 여름", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_REGULAR, false);
        add("올리브 니트 반팔 폴로", ClothingConstants.CATEGORY_TOP, "올리브", ClothingConstants.THICKNESS_THIN, "미니멀 / 댄디 / 캐주얼", "olive_knit_short_sleeve_polo.png", "봄 / 여름", ClothingConstants.MATERIAL_KNIT, ClothingConstants.FIT_REGULAR, false);
        add("페일 옐로우 크링클 반팔 셔츠", ClothingConstants.CATEGORY_TOP, "페일 옐로우", ClothingConstants.THICKNESS_THIN, "캐주얼 / 미니멀", "pale_yellow_crinkle_short_sleeve_shirt.png", "봄 / 여름", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_REGULAR, false);
        add("세이지 그린 테리 반팔 폴로", ClothingConstants.CATEGORY_TOP, "세이지 그린", ClothingConstants.THICKNESS_THIN, "캐주얼 / 댄디", "sage_green_terry_short_sleeve_polo.png", "봄 / 여름", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_REGULAR, false);
        add("실버 그레이 풋볼 메시 저지", ClothingConstants.CATEGORY_TOP, "실버 그레이", ClothingConstants.THICKNESS_THIN, "스포티 / 스트릿", "silver_gray_football_mesh_jersey.png", "봄 / 여름", ClothingConstants.MATERIAL_MESH, ClothingConstants.FIT_OVERSIZED, false);
        add("스카이블루 린넨 반팔 셔츠", ClothingConstants.CATEGORY_TOP, "스카이블루", ClothingConstants.THICKNESS_THIN, "미니멀 / 댄디 / 캐주얼", "skyblue_linen_short_sleeve_shirt.png", "봄 / 여름", ClothingConstants.MATERIAL_LINEN, ClothingConstants.FIT_REGULAR, false);
        add("워싱 브라운 그래픽 반팔 티셔츠", ClothingConstants.CATEGORY_TOP, "워싱 브라운", ClothingConstants.THICKNESS_THIN, "스트릿 / 캐주얼", "washed_brown_graphic_tshirt.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_OVERSIZED, false);

        // ==================== 하의 ====================
        add("청바지", ClothingConstants.CATEGORY_BOTTOM, "파랑", ClothingConstants.THICKNESS_MEDIUM, ClothingConstants.STYLE_CASUAL, "blue_jeans.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_DENIM, ClothingConstants.FIT_REGULAR, false);
        add("검정 슬랙스", ClothingConstants.CATEGORY_BOTTOM, "검정", ClothingConstants.THICKNESS_MEDIUM, "미니멀 / 댄디 / 포멀", "black_slacks.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_REGULAR, false);
        add("중청 와이드 데님 팬츠", ClothingConstants.CATEGORY_BOTTOM, "중청", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 스트릿", "medium_blue_wide_denim_pants.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_DENIM, ClothingConstants.FIT_WIDE, false);
        add("흑청 스트레이트 데님 팬츠", ClothingConstants.CATEGORY_BOTTOM, "흑청", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 스트릿", "black_washed_straight_denim_pants.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_DENIM, ClothingConstants.FIT_REGULAR, false);
        add("카키 카고 팬츠", ClothingConstants.CATEGORY_BOTTOM, "카키", ClothingConstants.THICKNESS_MEDIUM, "스트릿 / 스포티", "khaki_cargo_pants.png", "봄 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_REGULAR, false);
        add("검정 테이퍼드 슬랙스", ClothingConstants.CATEGORY_BOTTOM, "검정", ClothingConstants.THICKNESS_MEDIUM, "미니멀 / 댄디 / 포멀", "black_tapered_slacks.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_TAPERED, false);
        add("차콜 와이드 슬랙스", ClothingConstants.CATEGORY_BOTTOM, "차콜", ClothingConstants.THICKNESS_MEDIUM, "미니멀 / 댄디 / 포멀", "charcoal_wide_slacks.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_WIDE, false);
        add("라이트 베이지 치노 팬츠", ClothingConstants.CATEGORY_BOTTOM, "베이지", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 미니멀 / 댄디", "light_beige_chino_pants.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_REGULAR, false);
        add("검정 조거 팬츠", ClothingConstants.CATEGORY_BOTTOM, "검정", ClothingConstants.THICKNESS_MEDIUM, "스포티 / 스트릿 / 캐주얼", "black_jogger_pants.png", "봄 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_TAPERED, false);
        add("네이비 트레이닝 팬츠", ClothingConstants.CATEGORY_BOTTOM, "네이비", ClothingConstants.THICKNESS_MEDIUM, "스포티 / 캐주얼", "navy_training_pants.png", "봄 / 가을", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_REGULAR, false);
        add("검정 나일론 반바지", ClothingConstants.CATEGORY_BOTTOM, "검정", ClothingConstants.THICKNESS_THIN, "스포티 / 스트릿 / 캐주얼", "black_nylon_shorts.png", ClothingConstants.SEASON_SUMMER, ClothingConstants.MATERIAL_NYLON, ClothingConstants.FIT_REGULAR, false);
        add("연청 데님 반바지", ClothingConstants.CATEGORY_BOTTOM, "연청", ClothingConstants.THICKNESS_THIN, "캐주얼 / 스트릿", "light_blue_denim_shorts.png", ClothingConstants.SEASON_SUMMER, ClothingConstants.MATERIAL_DENIM, ClothingConstants.FIT_REGULAR, false);
        add("아이보리 코튼 팬츠", ClothingConstants.CATEGORY_BOTTOM, "아이보리", ClothingConstants.THICKNESS_MEDIUM, "미니멀 / 댄디 / 캐주얼", "ivory_cotton_pants.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_REGULAR, false);
        add("차콜 파라슈트 카고 팬츠", ClothingConstants.CATEGORY_BOTTOM, "차콜", ClothingConstants.THICKNESS_THIN, "스트릿 / 스포티", "charcoal_parachute_cargo_pants.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_NYLON, ClothingConstants.FIT_WIDE, false);
        add("워싱 그레이 디스트로이드 와이드 데님", ClothingConstants.CATEGORY_BOTTOM, "워싱 그레이", ClothingConstants.THICKNESS_MEDIUM, "스트릿 / 캐주얼", "washed_gray_distressed_wide_denim.png", "봄 / 가을 / 겨울", ClothingConstants.MATERIAL_DENIM, ClothingConstants.FIT_WIDE, false);
        add("블랙 코팅 와이드 팬츠", ClothingConstants.CATEGORY_BOTTOM, "검정", ClothingConstants.THICKNESS_MEDIUM, "스트릿 / 미니멀", "black_coated_wide_pants.png", "가을 / 겨울", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_WIDE, false);

        // 추가 여름 하의
        add("블루그레이 나일론 사이드라인 트랙 팬츠", ClothingConstants.CATEGORY_BOTTOM, "블루그레이", ClothingConstants.THICKNESS_THIN, "스포티 / 스트릿", "blue_gray_nylon_sideline_track_pants.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_NYLON, ClothingConstants.FIT_WIDE, false);
        add("초콜릿 브라운 구르카 버뮤다 쇼츠", ClothingConstants.CATEGORY_BOTTOM, "초콜릿 브라운", ClothingConstants.THICKNESS_MEDIUM, "댄디 / 미니멀", "chocolate_brown_gurkha_bermuda_shorts.png", "봄 / 여름", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_WIDE, false);
        add("크림 플리츠 버뮤다 쇼츠", ClothingConstants.CATEGORY_BOTTOM, "크림", ClothingConstants.THICKNESS_THIN, "미니멀 / 댄디", "cream_pleated_bermuda_shorts.png", "봄 / 여름", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_WIDE, false);
        add("에크루 투플리츠 와이드 코튼 팬츠", ClothingConstants.CATEGORY_BOTTOM, "에크루", ClothingConstants.THICKNESS_MEDIUM, "미니멀 / 댄디 / 캐주얼", "ecru_two_pleat_wide_cotton_pants.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_WIDE, false);
        add("라이트 그레이 테크 카고 쇼츠", ClothingConstants.CATEGORY_BOTTOM, "라이트 그레이", ClothingConstants.THICKNESS_THIN, "스트릿 / 스포티", "light_gray_tech_cargo_shorts.png", ClothingConstants.SEASON_SUMMER, ClothingConstants.MATERIAL_NYLON, ClothingConstants.FIT_WIDE, false);
        add("네이비 쿨링 와이드 슬랙스", ClothingConstants.CATEGORY_BOTTOM, "네이비", ClothingConstants.THICKNESS_THIN, "미니멀 / 댄디 / 포멀", "navy_cooling_wide_slacks.png", "봄 / 여름", ClothingConstants.MATERIAL_POLYESTER, ClothingConstants.FIT_WIDE, false);
        add("올리브 나일론 와이드 버뮤다 쇼츠", ClothingConstants.CATEGORY_BOTTOM, "올리브", ClothingConstants.THICKNESS_THIN, "스트릿 / 스포티 / 캐주얼", "olive_nylon_wide_bermuda_shorts.png", ClothingConstants.SEASON_SUMMER, ClothingConstants.MATERIAL_NYLON, ClothingConstants.FIT_WIDE, false);
        add("샌드 베이지 린넨 밴딩 팬츠", ClothingConstants.CATEGORY_BOTTOM, "샌드 베이지", ClothingConstants.THICKNESS_THIN, "미니멀 / 캐주얼 / 댄디", "sand_beige_linen_banding_pants.png", "봄 / 여름", ClothingConstants.MATERIAL_LINEN, ClothingConstants.FIT_WIDE, false);
        add("워싱 블랙 데님 버뮤다 쇼츠", ClothingConstants.CATEGORY_BOTTOM, "워싱 블랙", ClothingConstants.THICKNESS_MEDIUM, "스트릿 / 캐주얼", "washed_black_denim_bermuda_shorts.png", "봄 / 여름", ClothingConstants.MATERIAL_DENIM, ClothingConstants.FIT_WIDE, false);

        // ==================== 신발 ====================
        add("흰색 스니커즈", ClothingConstants.CATEGORY_SHOES, "흰색", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 미니멀", "white_sneakers.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_OTHER, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("블랙 청키 스니커즈", ClothingConstants.CATEGORY_SHOES, "검정", ClothingConstants.THICKNESS_THICK, "스트릿 / 스포티", "black_chunky_sneakers.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_OTHER, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("레드·블랙 하이탑 스니커즈", ClothingConstants.CATEGORY_SHOES, "레드·블랙", ClothingConstants.THICKNESS_THICK, "스트릿 / 캐주얼", "red_black_hightop_sneakers.png", ClothingConstants.SEASON_ALL, "캔버스", ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("실버 메탈릭 러닝화", ClothingConstants.CATEGORY_SHOES, "실버", ClothingConstants.THICKNESS_MEDIUM, "스포티 / 스트릿", "silver_metallic_running_shoes.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_MESH, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("올블랙 테크 러닝화", ClothingConstants.CATEGORY_SHOES, "검정", ClothingConstants.THICKNESS_MEDIUM, "스포티 / 스트릿 / 미니멀", "all_black_tech_running_shoes.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_MESH, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("다크 브라운 스웨이드 페니 로퍼", ClothingConstants.CATEGORY_SHOES, "다크 브라운", ClothingConstants.THICKNESS_MEDIUM, "댄디 / 포멀 / 미니멀", "dark_brown_suede_penny_loafers.png", "봄 / 가을", ClothingConstants.MATERIAL_SUEDE, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("블랙 레더 페니 로퍼", ClothingConstants.CATEGORY_SHOES, "검정", ClothingConstants.THICKNESS_MEDIUM, "댄디 / 포멀 / 미니멀", "black_leather_penny_loafers.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_LEATHER, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("블랙 플랫폼 더비슈즈", ClothingConstants.CATEGORY_SHOES, "검정", ClothingConstants.THICKNESS_THICK, "포멀 / 댄디 / 스트릿", "black_platform_derby_shoes.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_LEATHER, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("블랙 레더 첼시부츠", ClothingConstants.CATEGORY_SHOES, "검정", ClothingConstants.THICKNESS_THICK, "포멀 / 댄디 / 미니멀 / 스트릿", "black_leather_chelsea_boots.png", "가을 / 겨울", ClothingConstants.MATERIAL_LEATHER, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("베이지 스웨이드 레트로 스니커즈", ClothingConstants.CATEGORY_SHOES, "베이지", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 미니멀 / 댄디", "beige_suede_retro_sneakers.png", "봄 / 가을", ClothingConstants.MATERIAL_SUEDE, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("네이비 레트로 러닝화", ClothingConstants.CATEGORY_SHOES, "네이비", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 스포티 / 스트릿", "navy_retro_running_shoes.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_MESH, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("아이보리 캔버스 슬립온", ClothingConstants.CATEGORY_SHOES, "아이보리", ClothingConstants.THICKNESS_THIN, "캐주얼 / 미니멀", "ivory_canvas_slip_on_shoes.png", "봄 / 여름", "캔버스", ClothingConstants.FIT_NOT_APPLICABLE, false);

        // 추가 여름 신발
        add("블랙 메시 피셔맨 샌들", ClothingConstants.CATEGORY_SHOES, "검정", ClothingConstants.THICKNESS_THIN, "미니멀 / 스트릿 / 캐주얼", "black_mesh_fisherman_sandals.png", ClothingConstants.SEASON_SUMMER, ClothingConstants.MATERIAL_MESH, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("크림 스웨이드 보트슈즈", ClothingConstants.CATEGORY_SHOES, "크림", ClothingConstants.THICKNESS_MEDIUM, "댄디 / 미니멀 / 캐주얼", "cream_suede_boat_shoes.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_SUEDE, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("다크 브라운 우븐 레더 로퍼", ClothingConstants.CATEGORY_SHOES, "다크 브라운", ClothingConstants.THICKNESS_MEDIUM, "댄디 / 포멀 / 미니멀", "dark_brown_woven_leather_loafers.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_LEATHER, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("딥 네이비 슬림 레더 스니커즈", ClothingConstants.CATEGORY_SHOES, "딥 네이비", ClothingConstants.THICKNESS_MEDIUM, "미니멀 / 댄디 / 캐주얼", "deep_navy_slim_leather_sneakers.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_LEATHER, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("올리브 테크 트레일 스니커즈", ClothingConstants.CATEGORY_SHOES, "올리브", ClothingConstants.THICKNESS_MEDIUM, "스포티 / 스트릿", "olive_tech_trail_sneakers.png", ClothingConstants.SEASON_ALL, ClothingConstants.MATERIAL_MESH, ClothingConstants.FIT_NOT_APPLICABLE, true);
        add("실버 메시 슬림 러너", ClothingConstants.CATEGORY_SHOES, "실버", ClothingConstants.THICKNESS_THIN, "스포티 / 스트릿 / 미니멀", "silver_mesh_slim_runner.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_MESH, ClothingConstants.FIT_NOT_APPLICABLE, false);

        // ==================== 모자 ====================
        add("검정 워싱 볼캡", ClothingConstants.CATEGORY_HAT, "워싱 블랙", ClothingConstants.THICKNESS_THIN, "스트릿 / 캐주얼 / 스포티", "washed_black_baseball_cap.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("네이비 코튼 볼캡", ClothingConstants.CATEGORY_HAT, "네이비", ClothingConstants.THICKNESS_THIN, "캐주얼 / 미니멀 / 스포티", "navy_cotton_baseball_cap.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("차콜 니트 비니", ClothingConstants.CATEGORY_HAT, "차콜", ClothingConstants.THICKNESS_THICK, "스트릿 / 캐주얼 / 미니멀", "charcoal_knit_beanie.png", "가을 / 겨울", ClothingConstants.MATERIAL_KNIT, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("베이지 코튼 버킷햇", ClothingConstants.CATEGORY_HAT, "베이지", ClothingConstants.THICKNESS_THIN, "캐주얼 / 스트릿 / 미니멀", "beige_cotton_bucket_hat.png", "봄 / 여름", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("올리브 나일론 캠프캡", ClothingConstants.CATEGORY_HAT, "올리브", ClothingConstants.THICKNESS_THIN, "스트릿 / 스포티 / 캐주얼", "olive_nylon_camp_cap.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_NYLON, ClothingConstants.FIT_NOT_APPLICABLE, true);
        add("브라운 코듀로이 볼캡", ClothingConstants.CATEGORY_HAT, "브라운", ClothingConstants.THICKNESS_MEDIUM, "캐주얼 / 댄디", "brown_corduroy_baseball_cap.png", "가을 / 겨울", ClothingConstants.MATERIAL_CORDUROY, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("블랙 메시 트러커캡", ClothingConstants.CATEGORY_HAT, "검정", ClothingConstants.THICKNESS_THIN, "스트릿 / 스포티 / 캐주얼", "black_mesh_trucker_cap.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_MESH, ClothingConstants.FIT_NOT_APPLICABLE, false);
        add("워싱 버건디 빈티지 볼캡", ClothingConstants.CATEGORY_HAT, "워싱 버건디", ClothingConstants.THICKNESS_THIN, "캐주얼 / 스트릿", "washed_burgundy_vintage_baseball_cap.png", "봄 / 여름 / 가을", ClothingConstants.MATERIAL_COTTON, ClothingConstants.FIT_NOT_APPLICABLE, false);
    }

    private void add(
            String name,
            String category,
            String color,
            String thickness,
            String style,
            String imageFileName,
            String seasons,
            String material,
            String fit,
            boolean waterproof) {

        String imagePath = "catalog_images/" + imageFileName;

        items.add(new ClothingItem(
                name,
                category,
                color,
                thickness,
                style,
                imagePath,
                seasons,
                material,
                fit,
                waterproof,
                false));
    }

    public ArrayList<ClothingItem> getItems() {
        return items;
    }

    public void addClothingItem(ClothingItem item) {
        if (item == null) {
            return;
        }

        if (containsClothingItem(item)) {
            return;
        }

        items.add(item);
    }

    public void addClothingItems(ArrayList<ClothingItem> clothingItems) {
        if (clothingItems == null) {
            return;
        }

        for (ClothingItem item : clothingItems) {
            addClothingItem(item);
        }
    }

    public boolean removeClothingItem(ClothingItem item) {
        if (item == null || !item.isCustomItem()) {
            return false;
        }

        ClothingItem matchingItem = findMatchingItem(item);

        if (matchingItem == null || !matchingItem.isCustomItem()) {
            return false;
        }

        return items.remove(matchingItem);
    }

    public ClothingItem findMatchingItem(ClothingItem targetItem) {
        if (targetItem == null) {
            return null;
        }

        for (ClothingItem item : items) {
            if (isSameClothing(item, targetItem)) {
                return item;
            }
        }

        return null;
    }

    public boolean containsClothingItem(ClothingItem targetItem) {
        return findMatchingItem(targetItem) != null;
    }

    private boolean isSameClothing(ClothingItem first, ClothingItem second) {
        String firstImagePath = first.getImagePath();
        String secondImagePath = second.getImagePath();

        if (firstImagePath != null
                && secondImagePath != null
                && firstImagePath.equals(secondImagePath)) {

            return true;
        }

        return equalsText(first.getName(), second.getName())
                && equalsText(first.getCategory(), second.getCategory());
    }

    private boolean equalsText(String first, String second) {
        if (first == null) {
            return second == null;
        }

        return first.equals(second);
    }
}
