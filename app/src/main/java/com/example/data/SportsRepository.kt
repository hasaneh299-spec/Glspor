package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R

object SportsRepository {

    val leagues: List<League> = listOf(
        League(
            id = "ucl",
            nameAr = "دوري أبطال أوروبا",
            nameEn = "UEFA Champions League",
            countryAr = "أوروبا",
            countryEn = "Europe",
            primaryColor = Color(0xFF0E1E5B),
            secondaryColor = Color(0xFF38BDF8),
            monogram = "UCL",
            priority = 0,
            espnSlug = "uefa.champions",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "laliga",
            nameAr = "الدوري الإسباني",
            nameEn = "LaLiga",
            countryAr = "إسبانيا",
            countryEn = "Spain",
            primaryColor = Color(0xFFFF4B44),
            secondaryColor = Color(0xFF1F2937),
            monogram = "LL",
            priority = 1,
            espnSlug = "esp.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/15.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "epl",
            nameAr = "الدوري الإنجليزي الممتاز",
            nameEn = "Premier League",
            countryAr = "إنجلترا",
            countryEn = "England",
            primaryColor = Color(0xFF3D195B),
            secondaryColor = Color(0xFF00FF85),
            monogram = "PL",
            priority = 2,
            espnSlug = "eng.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/23.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "spl",
            nameAr = "دوري روشن السعودي",
            nameEn = "Saudi Pro League",
            countryAr = "السعودية",
            countryEn = "Saudi Arabia",
            primaryColor = Color(0xFF0B6E4F),
            secondaryColor = Color(0xFFD4AF37),
            monogram = "RSL",
            priority = 3,
            espnSlug = "ksa.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2488.png",
            region = LeagueRegion.ARAB_REGIONAL
        ),
        League(
            id = "seriea",
            nameAr = "الدوري الإيطالي",
            nameEn = "Serie A",
            countryAr = "إيطاليا",
            countryEn = "Italy",
            primaryColor = Color(0xFF008FD7),
            secondaryColor = Color(0xFF022668),
            monogram = "SA",
            priority = 4,
            espnSlug = "ita.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/12.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "bundes",
            nameAr = "الدوري الألماني",
            nameEn = "Bundesliga",
            countryAr = "ألمانيا",
            countryEn = "Germany",
            primaryColor = Color(0xFFD20515),
            secondaryColor = Color(0xFF111827),
            monogram = "BL",
            priority = 5,
            espnSlug = "ger.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/10.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "ligue1",
            nameAr = "الدوري الفرنسي",
            nameEn = "Ligue 1",
            countryAr = "فرنسا",
            countryEn = "France",
            primaryColor = Color(0xFF091C3E),
            secondaryColor = Color(0xFFDAE025),
            monogram = "L1",
            priority = 6,
            espnSlug = "fra.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/9.png",
            region = LeagueRegion.EUROPE
        ),
        // Arab, Gulf, African & Asian Competitions
        League(
            id = "alg1",
            nameAr = "الدوري الجزائري المحترف الأول",
            nameEn = "Algerian Ligue 1",
            countryAr = "الجزائر",
            countryEn = "Algeria",
            primaryColor = Color(0xFF006233),
            secondaryColor = Color(0xFFD21034),
            monogram = "DZ1",
            priority = 4,
            espnSlug = "",
            logoUrl = "https://r2.thesportsdb.com/images/media/league/badge/ac4ga11714895756.png",
            region = LeagueRegion.ARAB_REGIONAL,
            scores365Id = 560
        ),
        League(
            id = "algcup",
            nameAr = "كأس الجزائر",
            nameEn = "Algerian Cup",
            countryAr = "الجزائر",
            countryEn = "Algeria",
            primaryColor = Color(0xFF047857),
            secondaryColor = Color(0xFFD21034),
            monogram = "DZC",
            priority = 11,
            espnSlug = "",
            logoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit,q_auto:eco,dpr_2,d_Competitions:default1.png/v1/Competitions/558",
            region = LeagueRegion.ARAB_REGIONAL,
            scores365Id = 558
        ),
        League(
            id = "algsuper",
            nameAr = "كأس السوبر الجزائري",
            nameEn = "Algerian Super Cup",
            countryAr = "الجزائر",
            countryEn = "Algeria",
            primaryColor = Color(0xFF065F46),
            secondaryColor = Color(0xFFEAB308),
            monogram = "DZS",
            priority = 12,
            espnSlug = "",
            logoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit,q_auto:eco,dpr_2,d_Competitions:default1.png/v2/Competitions/6165",
            region = LeagueRegion.ARAB_REGIONAL,
            scores365Id = 6165
        ),
        League(
            id = "alg2",
            nameAr = "الدوري الجزائري القسم الثاني",
            nameEn = "Algerian Ligue 2",
            countryAr = "الجزائر",
            countryEn = "Algeria",
            primaryColor = Color(0xFF166534),
            secondaryColor = Color(0xFFFFFFFF),
            monogram = "DZ2",
            priority = 16,
            espnSlug = "",
            logoUrl = "https://r2.thesportsdb.com/images/media/league/badge/4vawyw1795621864.png",
            region = LeagueRegion.ARAB_REGIONAL,
            scores365Id = 5802
        ),
        League(
            id = "cafcl",
            nameAr = "دوري أبطال أفريقيا",
            nameEn = "CAF Champions League",
            countryAr = "أفريقيا",
            countryEn = "Africa",
            primaryColor = Color(0xFF006B3F),
            secondaryColor = Color(0xFFFCD116),
            monogram = "CAF",
            priority = 7,
            espnSlug = "caf.champions",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/1219.png",
            region = LeagueRegion.ARAB_REGIONAL
        ),
        League(
            id = "afcelite",
            nameAr = "دوري أبطال آسيا للنخبة",
            nameEn = "AFC Champions League Elite",
            countryAr = "آسيا",
            countryEn = "Asia",
            primaryColor = Color(0xFF0D2B5B),
            secondaryColor = Color(0xFF22D3EE),
            monogram = "ACL",
            priority = 8,
            espnSlug = "afc.champions",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2200.png",
            region = LeagueRegion.ARAB_REGIONAL
        ),
        League(
            id = "ksakingcup",
            nameAr = "كأس خادم الحرمين الشريفين",
            nameEn = "Saudi King's Cup",
            countryAr = "السعودية",
            countryEn = "Saudi Arabia",
            primaryColor = Color(0xFF065F46),
            secondaryColor = Color(0xFFEAB308),
            monogram = "KSC",
            priority = 9,
            espnSlug = "ksa.kings.cup",
            logoUrl = null,
            region = LeagueRegion.ARAB_REGIONAL
        ),
        League(
            id = "cafconfed",
            nameAr = "كأس الكونفدرالية الأفريقية",
            nameEn = "CAF Confederation Cup",
            countryAr = "أفريقيا",
            countryEn = "Africa",
            primaryColor = Color(0xFF14532D),
            secondaryColor = Color(0xFFF59E0B),
            monogram = "CCC",
            priority = 10,
            espnSlug = "caf.confed",
            logoUrl = null,
            region = LeagueRegion.ARAB_REGIONAL
        ),
        League(
            id = "afcon",
            nameAr = "كأس أمم أفريقيا",
            nameEn = "Africa Cup of Nations",
            countryAr = "أفريقيا",
            countryEn = "Africa",
            primaryColor = Color(0xFF15803D),
            secondaryColor = Color(0xFFFACC15),
            monogram = "AFN",
            priority = 11,
            espnSlug = "caf.nations",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/76.png",
            region = LeagueRegion.ARAB_REGIONAL
        ),
        League(
            id = "asiancup",
            nameAr = "كأس آسيا",
            nameEn = "AFC Asian Cup",
            countryAr = "آسيا",
            countryEn = "Asia",
            primaryColor = Color(0xFF1E3A8A),
            secondaryColor = Color(0xFFF59E0B),
            monogram = "ASC",
            priority = 12,
            espnSlug = "afc.asian.cup",
            logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/2243.png",
            region = LeagueRegion.ARAB_REGIONAL
        ),
        League(
            id = "afc2",
            nameAr = "دوري أبطال آسيا 2",
            nameEn = "AFC Champions League Two",
            countryAr = "آسيا",
            countryEn = "Asia",
            primaryColor = Color(0xFF0E7490),
            secondaryColor = Color(0xFF0F172A),
            monogram = "AC2",
            priority = 13,
            espnSlug = "afc.cup",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2243.png",
            region = LeagueRegion.ARAB_REGIONAL
        ),
        League(
            id = "chan",
            nameAr = "كأس أمم أفريقيا للمحليين",
            nameEn = "African Nations Championship",
            countryAr = "أفريقيا",
            countryEn = "Africa",
            primaryColor = Color(0xFF047857),
            secondaryColor = Color(0xFFEF4444),
            monogram = "CHN",
            priority = 14,
            espnSlug = "caf.championship",
            logoUrl = null,
            region = LeagueRegion.ARAB_REGIONAL
        ),
        League(
            id = "wcq_caf",
            nameAr = "تصفيات كأس العالم - أفريقيا",
            nameEn = "World Cup Qualifying - CAF",
            countryAr = "أفريقيا",
            countryEn = "Africa",
            primaryColor = Color(0xFF166534),
            secondaryColor = Color(0xFFEAB308),
            monogram = "QAF",
            priority = 15,
            espnSlug = "fifa.worldq.caf",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/63.png",
            region = LeagueRegion.ARAB_REGIONAL
        ),
        League(
            id = "wcq_afc",
            nameAr = "تصفيات كأس العالم - آسيا",
            nameEn = "World Cup Qualifying - AFC",
            countryAr = "آسيا",
            countryEn = "Asia",
            primaryColor = Color(0xFF1D4ED8),
            secondaryColor = Color(0xFF38BDF8),
            monogram = "QAS",
            priority = 16,
            espnSlug = "fifa.worldq.afc",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/62.png",
            region = LeagueRegion.ARAB_REGIONAL
        ),
        // Additional European Leagues & Competitions
        League(
            id = "uel",
            nameAr = "الدوري الأوروبي",
            nameEn = "UEFA Europa League",
            countryAr = "أوروبا",
            countryEn = "Europe",
            primaryColor = Color(0xFFF36C21),
            secondaryColor = Color(0xFF111827),
            monogram = "UEL",
            priority = 17,
            espnSlug = "uefa.europa",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2310.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "uecl",
            nameAr = "دوري المؤتمر الأوروبي",
            nameEn = "UEFA Conference League",
            countryAr = "أوروبا",
            countryEn = "Europe",
            primaryColor = Color(0xFF00BE14),
            secondaryColor = Color(0xFF0F172A),
            monogram = "UEC",
            priority = 18,
            espnSlug = "uefa.europa.conf",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/20296.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "unl",
            nameAr = "دوري الأمم الأوروبية",
            nameEn = "UEFA Nations League",
            countryAr = "أوروبا",
            countryEn = "Europe",
            primaryColor = Color(0xFF1E40AF),
            secondaryColor = Color(0xFFEC4899),
            monogram = "UNL",
            priority = 19,
            espnSlug = "uefa.nations",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2395.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "primeira",
            nameAr = "الدوري البرتغالي",
            nameEn = "Primeira Liga",
            countryAr = "البرتغال",
            countryEn = "Portugal",
            primaryColor = Color(0xFF1D4ED8),
            secondaryColor = Color(0xFFEF4444),
            monogram = "LP",
            priority = 20,
            espnSlug = "por.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/14.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "eredivisie",
            nameAr = "الدوري الهولندي",
            nameEn = "Eredivisie",
            countryAr = "هولندا",
            countryEn = "Netherlands",
            primaryColor = Color(0xFF0B1F4D),
            secondaryColor = Color(0xFFFF6600),
            monogram = "ERE",
            priority = 21,
            espnSlug = "ned.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/11.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "superlig",
            nameAr = "الدوري التركي الممتاز",
            nameEn = "Turkish Süper Lig",
            countryAr = "تركيا",
            countryEn = "Turkey",
            primaryColor = Color(0xFFC8102E),
            secondaryColor = Color(0xFF1F2937),
            monogram = "TSL",
            priority = 22,
            espnSlug = "tur.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/18.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "belpro",
            nameAr = "الدوري البلجيكي الممتاز",
            nameEn = "Belgian Pro League",
            countryAr = "بلجيكا",
            countryEn = "Belgium",
            primaryColor = Color(0xFF111827),
            secondaryColor = Color(0xFFF59E0B),
            monogram = "BPL",
            priority = 23,
            espnSlug = "bel.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/6.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "scottish",
            nameAr = "الدوري الاسكتلندي الممتاز",
            nameEn = "Scottish Premiership",
            countryAr = "اسكتلندا",
            countryEn = "Scotland",
            primaryColor = Color(0xFF1E3A8A),
            secondaryColor = Color(0xFF38BDF8),
            monogram = "SPL",
            priority = 24,
            espnSlug = "sco.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/45.png",
            region = LeagueRegion.EUROPE
        ),
        League(
            id = "championship",
            nameAr = "دوري الدرجة الأولى الإنجليزي",
            nameEn = "EFL Championship",
            countryAr = "إنجلترا",
            countryEn = "England",
            primaryColor = Color(0xFF1D4ED8),
            secondaryColor = Color(0xFF93C5FD),
            monogram = "EFL",
            priority = 25,
            espnSlug = "eng.2",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/24.png",
            region = LeagueRegion.EUROPE
        ),
        // Major Domestic Cups
        League(
            id = "copadelrey",
            nameAr = "كأس ملك إسبانيا",
            nameEn = "Copa del Rey",
            countryAr = "إسبانيا",
            countryEn = "Spain",
            primaryColor = Color(0xFFB91C1C),
            secondaryColor = Color(0xFFFACC15),
            monogram = "CDR",
            priority = 26,
            espnSlug = "esp.copa_del_rey",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/80.png",
            region = LeagueRegion.CUPS
        ),
        League(
            id = "supercopa",
            nameAr = "كأس السوبر الإسباني",
            nameEn = "Spanish Supercopa",
            countryAr = "إسبانيا",
            countryEn = "Spain",
            primaryColor = Color(0xFF991B1B),
            secondaryColor = Color(0xFFD4AF37),
            monogram = "SUP",
            priority = 27,
            espnSlug = "esp.super_cup",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/431.png",
            region = LeagueRegion.CUPS
        ),
        League(
            id = "facup",
            nameAr = "كأس الاتحاد الإنجليزي",
            nameEn = "FA Cup",
            countryAr = "إنجلترا",
            countryEn = "England",
            primaryColor = Color(0xFFE11D48),
            secondaryColor = Color(0xFF111827),
            monogram = "FA",
            priority = 28,
            espnSlug = "eng.fa",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/40.png",
            region = LeagueRegion.CUPS
        ),
        League(
            id = "carabao",
            nameAr = "كأس الرابطة الإنجليزية",
            nameEn = "Carabao Cup",
            countryAr = "إنجلترا",
            countryEn = "England",
            primaryColor = Color(0xFF047857),
            secondaryColor = Color(0xFF10B981),
            monogram = "EFC",
            priority = 29,
            espnSlug = "eng.league_cup",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/41.png",
            region = LeagueRegion.CUPS
        ),
        League(
            id = "coppaitalia",
            nameAr = "كأس إيطاليا",
            nameEn = "Coppa Italia",
            countryAr = "إيطاليا",
            countryEn = "Italy",
            primaryColor = Color(0xFF0F766E),
            secondaryColor = Color(0xFFDC2626),
            monogram = "CIT",
            priority = 30,
            espnSlug = "ita.coppa_italia",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2192.png",
            region = LeagueRegion.CUPS
        ),
        League(
            id = "dfbpokal",
            nameAr = "كأس ألمانيا",
            nameEn = "DFB-Pokal",
            countryAr = "ألمانيا",
            countryEn = "Germany",
            primaryColor = Color(0xFF14532D),
            secondaryColor = Color(0xFFEAB308),
            monogram = "DFB",
            priority = 31,
            espnSlug = "ger.dfb_pokal",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/2061.png",
            region = LeagueRegion.CUPS
        ),
        League(
            id = "coupedefrance",
            nameAr = "كأس فرنسا",
            nameEn = "Coupe de France",
            countryAr = "فرنسا",
            countryEn = "France",
            primaryColor = Color(0xFF1E3A8A),
            secondaryColor = Color(0xFFEF4444),
            monogram = "CDF",
            priority = 32,
            espnSlug = "fra.coupe_de_france",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/182.png",
            region = LeagueRegion.CUPS
        ),
        // World & Americas Competitions
        League(
            id = "worldcup",
            nameAr = "كأس العالم",
            nameEn = "FIFA World Cup",
            countryAr = "دولي",
            countryEn = "World",
            primaryColor = Color(0xFF7F1D1D),
            secondaryColor = Color(0xFFD4AF37),
            monogram = "WC",
            priority = 33,
            espnSlug = "fifa.world",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/4.png",
            region = LeagueRegion.WORLD
        ),
        League(
            id = "cwc",
            nameAr = "كأس العالم للأندية",
            nameEn = "FIFA Club World Cup",
            countryAr = "دولي",
            countryEn = "World",
            primaryColor = Color(0xFF0F172A),
            secondaryColor = Color(0xFFEAB308),
            monogram = "CWC",
            priority = 34,
            espnSlug = "fifa.cwc",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/1932.png",
            region = LeagueRegion.WORLD
        ),
        League(
            id = "friendly",
            nameAr = "مباريات دولية ودية",
            nameEn = "International Friendly",
            countryAr = "دولي",
            countryEn = "World",
            primaryColor = Color(0xFF334155),
            secondaryColor = Color(0xFF94A3B8),
            monogram = "INT",
            priority = 35,
            espnSlug = "fifa.friendly",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/53.png",
            region = LeagueRegion.WORLD
        ),
        League(
            id = "mls",
            nameAr = "الدوري الأمريكي",
            nameEn = "MLS",
            countryAr = "الولايات المتحدة",
            countryEn = "USA",
            primaryColor = Color(0xFF0F172A),
            secondaryColor = Color(0xFFEF4444),
            monogram = "MLS",
            priority = 36,
            espnSlug = "usa.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/19.png",
            region = LeagueRegion.WORLD
        ),
        League(
            id = "brasileirao",
            nameAr = "الدوري البرازيلي",
            nameEn = "Brazilian Serie A",
            countryAr = "البرازيل",
            countryEn = "Brazil",
            primaryColor = Color(0xFF009739),
            secondaryColor = Color(0xFFFEDF00),
            monogram = "BRA",
            priority = 37,
            espnSlug = "bra.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/85.png",
            region = LeagueRegion.WORLD
        ),
        League(
            id = "argliga",
            nameAr = "الدوري الأرجنتيني",
            nameEn = "Argentine Liga Profesional",
            countryAr = "الأرجنتين",
            countryEn = "Argentina",
            primaryColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFF0F172A),
            monogram = "ARG",
            priority = 38,
            espnSlug = "arg.1",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/1.png",
            region = LeagueRegion.WORLD
        ),
        League(
            id = "libertadores",
            nameAr = "كوبا ليبرتادوريس",
            nameEn = "CONMEBOL Libertadores",
            countryAr = "أمريكا الجنوبية",
            countryEn = "South America",
            primaryColor = Color(0xFF1F2937),
            secondaryColor = Color(0xFFD97706),
            monogram = "LIB",
            priority = 39,
            espnSlug = "conmebol.libertadores",
            logoUrl = "https://a.espncdn.com/i/leaguelogos/soccer/500/58.png",
            region = LeagueRegion.WORLD
        )
    )

    val teams: List<Team> = listOf(
        Team(
            id = "rm", nameAr = "ريال مدريد", nameEn = "Real Madrid",
            shortNameAr = "ريال مدريد", shortNameEn = "Real Madrid",
            countryAr = "إسبانيا", countryEn = "Spain", leagueId = "laliga",
            primaryColor = Color(0xFFFFFFFF), secondaryColor = Color(0xFFD4AF37), accentColor = Color(0xFF1E3A8A),
            monogram = "RM", crestStyle = CrestStyle.CROWN_CIRCLE, isTrending = true,
            stadiumAr = "سانتياغو برنابيو", stadiumEn = "Santiago Bernabeu",
            coachAr = "تشابي ألونسو", coachEn = "Xabi Alonso", founded = 1902,
            squadSize = 27, foreignPlayers = 21, averageAge = 25.6f, marketValue = "€1.4B",
            seasonGoals = 47, goalsConceded = 14, matchesPlayed = 18,
            penaltyGoals = 5, missedPenalties = 2, cleanSheets = 7,
            yellowCards = 34, redCards = 4, disallowedGoals = 5, ownGoals = 0, hitCrossbar = 12,
            lastFive = listOf(FormResult.W, FormResult.W, FormResult.D, FormResult.W, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/86.png"
        ),
        Team(
            id = "fcb", nameAr = "برشلونة", nameEn = "Barcelona",
            shortNameAr = "برشلونة", shortNameEn = "Barcelona",
            countryAr = "إسبانيا", countryEn = "Spain", leagueId = "laliga",
            primaryColor = Color(0xFF004D98), secondaryColor = Color(0xFFA50044), accentColor = Color(0xFFEDBB00),
            monogram = "FCB", crestStyle = CrestStyle.STRIPE_SHIELD, isTrending = true,
            stadiumAr = "كامب نو", stadiumEn = "Spotify Camp Nou",
            coachAr = "هانز فليك", coachEn = "Hansi Flick", founded = 1899,
            squadSize = 26, foreignPlayers = 10, averageAge = 23.8f, marketValue = "€1.1B",
            seasonGoals = 51, goalsConceded = 17, matchesPlayed = 18,
            penaltyGoals = 4, missedPenalties = 0, cleanSheets = 6,
            yellowCards = 29, redCards = 1, disallowedGoals = 3, ownGoals = 1, hitCrossbar = 9,
            lastFive = listOf(FormResult.W, FormResult.W, FormResult.L, FormResult.W, FormResult.D),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/83.png"
        ),
        Team(
            id = "bilbao", nameAr = "أتلتيك بيلباو", nameEn = "Athletic Bilbao",
            shortNameAr = "بيلباو", shortNameEn = "A.Bilbao",
            countryAr = "إسبانيا", countryEn = "Spain", leagueId = "laliga",
            primaryColor = Color(0xFFDC2626), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFF111827),
            monogram = "AB", crestStyle = CrestStyle.STRIPE_SHIELD, isTrending = false,
            stadiumAr = "سان ماميس", stadiumEn = "San Mames",
            coachAr = "إرنستو فالفيردي", coachEn = "Ernesto Valverde", founded = 1898,
            squadSize = 25, foreignPlayers = 1, averageAge = 26.2f, marketValue = "€360M",
            seasonGoals = 29, goalsConceded = 18, matchesPlayed = 17,
            penaltyGoals = 3, missedPenalties = 1, cleanSheets = 7,
            yellowCards = 32, redCards = 1, disallowedGoals = 2, ownGoals = 0, hitCrossbar = 6,
            lastFive = listOf(FormResult.W, FormResult.D, FormResult.W, FormResult.D, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/93.png"
        ),
        Team(
            id = "betis", nameAr = "ريال بيتيس", nameEn = "Real Betis",
            shortNameAr = "ريال بيتيس", shortNameEn = "Real Betis",
            countryAr = "إسبانيا", countryEn = "Spain", leagueId = "laliga",
            primaryColor = Color(0xFF00954C), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFFD4AF37),
            monogram = "RB", crestStyle = CrestStyle.DIAMOND, isTrending = false,
            stadiumAr = "بينيتو فيامارين", stadiumEn = "Benito Villamarin",
            coachAr = "مانويل بيليجريني", coachEn = "Manuel Pellegrini", founded = 1907,
            squadSize = 26, foreignPlayers = 12, averageAge = 27.1f, marketValue = "€240M",
            seasonGoals = 25, goalsConceded = 20, matchesPlayed = 17,
            penaltyGoals = 2, missedPenalties = 1, cleanSheets = 5,
            yellowCards = 36, redCards = 2, disallowedGoals = 1, ownGoals = 1, hitCrossbar = 5,
            lastFive = listOf(FormResult.W, FormResult.D, FormResult.D, FormResult.W, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/244.png"
        ),
        Team(
            id = "atm", nameAr = "أتلتيكو مدريد", nameEn = "Atlético de Madrid",
            shortNameAr = "أتلتيكو", shortNameEn = "Atletico",
            countryAr = "إسبانيا", countryEn = "Spain", leagueId = "laliga",
            primaryColor = Color(0xFFCB3524), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFF1D3557),
            monogram = "ATM", crestStyle = CrestStyle.STRIPE_SHIELD, isTrending = true,
            stadiumAr = "ميتروبوليتانو", stadiumEn = "Metropolitano",
            coachAr = "دييغو سيميوني", coachEn = "Diego Simeone", founded = 1903,
            squadSize = 25, foreignPlayers = 16, averageAge = 27.8f, marketValue = "€540M",
            seasonGoals = 34, goalsConceded = 13, matchesPlayed = 18,
            penaltyGoals = 3, missedPenalties = 0, cleanSheets = 9,
            yellowCards = 38, redCards = 2, disallowedGoals = 2, ownGoals = 0, hitCrossbar = 4,
            lastFive = listOf(FormResult.W, FormResult.W, FormResult.W, FormResult.D, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/1068.png"
        ),
        Team(
            id = "che", nameAr = "تشيلسي", nameEn = "Chelsea FC",
            shortNameAr = "تشيلسي", shortNameEn = "Chelsea",
            countryAr = "إنجلترا", countryEn = "England", leagueId = "epl",
            primaryColor = Color(0xFF034694), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFFDBA111),
            monogram = "CFC", crestStyle = CrestStyle.CIRCLE, isTrending = true,
            stadiumAr = "ستامفورد بريدج", stadiumEn = "Stamford Bridge",
            coachAr = "إنزو ماريسكا", coachEn = "Enzo Maresca", founded = 1905,
            squadSize = 28, foreignPlayers = 19, averageAge = 23.6f, marketValue = "€960M",
            seasonGoals = 38, goalsConceded = 19, matchesPlayed = 16,
            penaltyGoals = 4, missedPenalties = 0, cleanSheets = 5,
            yellowCards = 41, redCards = 1, disallowedGoals = 3, ownGoals = 0, hitCrossbar = 7,
            lastFive = listOf(FormResult.W, FormResult.W, FormResult.D, FormResult.W, FormResult.L),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/363.png"
        ),
        Team(
            id = "avl", nameAr = "أستون فيلا", nameEn = "Aston Villa",
            shortNameAr = "أستون فيلا", shortNameEn = "Aston Villa",
            countryAr = "إنجلترا", countryEn = "England", leagueId = "epl",
            primaryColor = Color(0xFF670E36), secondaryColor = Color(0xFF95BFE5), accentColor = Color(0xFFFEE505),
            monogram = "AVL", crestStyle = CrestStyle.SHIELD, isTrending = false,
            stadiumAr = "فيلا بارك", stadiumEn = "Villa Park",
            coachAr = "أوناي إيمري", coachEn = "Unai Emery", founded = 1874,
            squadSize = 26, foreignPlayers = 15, averageAge = 26.4f, marketValue = "€610M",
            seasonGoals = 29, goalsConceded = 21, matchesPlayed = 16,
            penaltyGoals = 2, missedPenalties = 1, cleanSheets = 4,
            yellowCards = 33, redCards = 1, disallowedGoals = 1, ownGoals = 0, hitCrossbar = 6,
            lastFive = listOf(FormResult.W, FormResult.L, FormResult.D, FormResult.W, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/362.png"
        ),
        Team(
            id = "mci", nameAr = "مانشستر سيتي", nameEn = "Manchester City",
            shortNameAr = "مان سيتي", shortNameEn = "Man City",
            countryAr = "إنجلترا", countryEn = "England", leagueId = "epl",
            primaryColor = Color(0xFF6CABDD), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFF1C2C5B),
            monogram = "MC", crestStyle = CrestStyle.CIRCLE, isTrending = true,
            stadiumAr = "الاتحاد", stadiumEn = "Etihad Stadium",
            coachAr = "بيب غوارديولا", coachEn = "Pep Guardiola", founded = 1880,
            squadSize = 24, foreignPlayers = 17, averageAge = 26.9f, marketValue = "€1.28B",
            seasonGoals = 36, goalsConceded = 18, matchesPlayed = 16,
            penaltyGoals = 3, missedPenalties = 1, cleanSheets = 6,
            yellowCards = 28, redCards = 0, disallowedGoals = 2, ownGoals = 0, hitCrossbar = 8,
            lastFive = listOf(FormResult.W, FormResult.D, FormResult.W, FormResult.W, FormResult.L),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/382.png"
        ),
        Team(
            id = "liv", nameAr = "ليفربول", nameEn = "Liverpool",
            shortNameAr = "ليفربول", shortNameEn = "Liverpool",
            countryAr = "إنجلترا", countryEn = "England", leagueId = "epl",
            primaryColor = Color(0xFFC8102E), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFF00B2A9),
            monogram = "LFC", crestStyle = CrestStyle.SHIELD, isTrending = true,
            stadiumAr = "أنفيلد", stadiumEn = "Anfield",
            coachAr = "آرني سلوت", coachEn = "Arne Slot", founded = 1892,
            squadSize = 25, foreignPlayers = 18, averageAge = 25.8f, marketValue = "€970M",
            seasonGoals = 41, goalsConceded = 12, matchesPlayed = 16,
            penaltyGoals = 4, missedPenalties = 0, cleanSheets = 8,
            yellowCards = 25, redCards = 1, disallowedGoals = 2, ownGoals = 0, hitCrossbar = 10,
            lastFive = listOf(FormResult.W, FormResult.W, FormResult.W, FormResult.D, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/364.png"
        ),
        Team(
            id = "ars", nameAr = "أرسنال", nameEn = "Arsenal",
            shortNameAr = "أرسنال", shortNameEn = "Arsenal",
            countryAr = "إنجلترا", countryEn = "England", leagueId = "epl",
            primaryColor = Color(0xFFEF0107), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFF9C824A),
            monogram = "ARS", crestStyle = CrestStyle.SHIELD, isTrending = true,
            stadiumAr = "الإمارات", stadiumEn = "Emirates Stadium",
            coachAr = "ميكيل أرتيتا", coachEn = "Mikel Arteta", founded = 1886,
            squadSize = 25, foreignPlayers = 17, averageAge = 25.4f, marketValue = "€1.15B",
            seasonGoals = 35, goalsConceded = 14, matchesPlayed = 16,
            penaltyGoals = 3, missedPenalties = 0, cleanSheets = 7,
            yellowCards = 30, redCards = 2, disallowedGoals = 1, ownGoals = 0, hitCrossbar = 7,
            lastFive = listOf(FormResult.W, FormResult.D, FormResult.W, FormResult.W, FormResult.D),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/359.png"
        ),
        Team(
            id = "mun", nameAr = "مانشستر يونايتد", nameEn = "Manchester United",
            shortNameAr = "مان يونايتد", shortNameEn = "Man United",
            countryAr = "إنجلترا", countryEn = "England", leagueId = "epl",
            primaryColor = Color(0xFFDA291C), secondaryColor = Color(0xFFFBE122), accentColor = Color(0xFF000000),
            monogram = "MU", crestStyle = CrestStyle.SHIELD, isTrending = true,
            stadiumAr = "أولد ترافورد", stadiumEn = "Old Trafford",
            coachAr = "روبن أموريم", coachEn = "Ruben Amorim", founded = 1878,
            squadSize = 27, foreignPlayers = 18, averageAge = 25.9f, marketValue = "€850M",
            seasonGoals = 27, goalsConceded = 21, matchesPlayed = 16,
            penaltyGoals = 2, missedPenalties = 1, cleanSheets = 5,
            yellowCards = 36, redCards = 1, disallowedGoals = 2, ownGoals = 1, hitCrossbar = 4,
            lastFive = listOf(FormResult.W, FormResult.L, FormResult.W, FormResult.D, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/360.png"
        ),
        Team(
            id = "hil", nameAr = "الهلال", nameEn = "Al Hilal",
            shortNameAr = "الهلال", shortNameEn = "Al Hilal",
            countryAr = "السعودية", countryEn = "Saudi Arabia", leagueId = "spl",
            primaryColor = Color(0xFF003B9E), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFF38BDF8),
            monogram = "HIL", crestStyle = CrestStyle.HEXAGON, isTrending = true,
            stadiumAr = "المملكة أرينا", stadiumEn = "Kingdom Arena",
            coachAr = "جورجي جيسوس", coachEn = "Jorge Jesus", founded = 1957,
            squadSize = 26, foreignPlayers = 8, averageAge = 27.3f, marketValue = "€245M",
            seasonGoals = 42, goalsConceded = 11, matchesPlayed = 15,
            penaltyGoals = 5, missedPenalties = 0, cleanSheets = 7,
            yellowCards = 22, redCards = 0, disallowedGoals = 2, ownGoals = 0, hitCrossbar = 6,
            lastFive = listOf(FormResult.W, FormResult.W, FormResult.W, FormResult.W, FormResult.D),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/7715.png"
        ),
        Team(
            id = "riy", nameAr = "الرياض", nameEn = "Al Riyadh",
            shortNameAr = "الرياض", shortNameEn = "Al Riyadh",
            countryAr = "السعودية", countryEn = "Saudi Arabia", leagueId = "spl",
            primaryColor = Color(0xFF8B1E24), secondaryColor = Color(0xFF111827), accentColor = Color(0xFFD4AF37),
            monogram = "RIY", crestStyle = CrestStyle.SHIELD, isTrending = false,
            stadiumAr = "استاد الأمير فيصل بن فهد", stadiumEn = "Prince Faisal Stadium",
            coachAr = "صبري لموشي", coachEn = "Sabri Lamouchi", founded = 1953,
            squadSize = 25, foreignPlayers = 7, averageAge = 27.9f, marketValue = "€38M",
            seasonGoals = 18, goalsConceded = 22, matchesPlayed = 15,
            penaltyGoals = 1, missedPenalties = 0, cleanSheets = 3,
            yellowCards = 31, redCards = 1, disallowedGoals = 0, ownGoals = 1, hitCrossbar = 2,
            lastFive = listOf(FormResult.L, FormResult.D, FormResult.W, FormResult.L, FormResult.D),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/18367.png"
        ),
        Team(
            id = "itt", nameAr = "الاتحاد", nameEn = "Al Ittihad",
            shortNameAr = "الاتحاد", shortNameEn = "Al Ittihad",
            countryAr = "السعودية", countryEn = "Saudi Arabia", leagueId = "spl",
            primaryColor = Color(0xFFFACC15), secondaryColor = Color(0xFF111827), accentColor = Color(0xFFFFFFFF),
            monogram = "ITT", crestStyle = CrestStyle.STRIPE_SHIELD, isTrending = true,
            stadiumAr = "الجوهرة المشعة", stadiumEn = "King Abdullah Sports City",
            coachAr = "لوران بلان", coachEn = "Laurent Blanc", founded = 1927,
            squadSize = 26, foreignPlayers = 8, averageAge = 26.8f, marketValue = "€180M",
            seasonGoals = 37, goalsConceded = 13, matchesPlayed = 15,
            penaltyGoals = 4, missedPenalties = 1, cleanSheets = 6,
            yellowCards = 27, redCards = 1, disallowedGoals = 1, ownGoals = 0, hitCrossbar = 5,
            lastFive = listOf(FormResult.W, FormResult.W, FormResult.W, FormResult.D, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/7716.png"
        ),
        Team(
            id = "sha", nameAr = "الشباب", nameEn = "Al Shabab",
            shortNameAr = "الشباب", shortNameEn = "Al Shabab",
            countryAr = "السعودية", countryEn = "Saudi Arabia", leagueId = "spl",
            primaryColor = Color(0xFF1F2937), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFFE5E7EB),
            monogram = "SHA", crestStyle = CrestStyle.CIRCLE, isTrending = false,
            stadiumAr = "نادي الشباب", stadiumEn = "Al Shabab Stadium",
            coachAr = "فاتح تريم", coachEn = "Fatih Terim", founded = 1947,
            squadSize = 25, foreignPlayers = 7, averageAge = 27.2f, marketValue = "€65M",
            seasonGoals = 23, goalsConceded = 15, matchesPlayed = 15,
            penaltyGoals = 2, missedPenalties = 0, cleanSheets = 5,
            yellowCards = 29, redCards = 1, disallowedGoals = 1, ownGoals = 0, hitCrossbar = 3,
            lastFive = listOf(FormResult.W, FormResult.D, FormResult.L, FormResult.W, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/7722.png"
        ),
        Team(
            id = "bay", nameAr = "بايرن ميونخ", nameEn = "FC Bayern",
            shortNameAr = "بايرن", shortNameEn = "FC Bayern",
            countryAr = "ألمانيا", countryEn = "Germany", leagueId = "bundes",
            primaryColor = Color(0xFFDC052D), secondaryColor = Color(0xFF0066B2), accentColor = Color(0xFFFFFFFF),
            monogram = "FCB", crestStyle = CrestStyle.CIRCLE, isTrending = true,
            stadiumAr = "أليانز أرينا", stadiumEn = "Allianz Arena",
            coachAr = "فينسنت كومباني", coachEn = "Vincent Kompany", founded = 1900,
            squadSize = 26, foreignPlayers = 15, averageAge = 26.2f, marketValue = "€940M",
            seasonGoals = 46, goalsConceded = 12, matchesPlayed = 15,
            penaltyGoals = 5, missedPenalties = 0, cleanSheets = 7,
            yellowCards = 21, redCards = 0, disallowedGoals = 3, ownGoals = 0, hitCrossbar = 8,
            lastFive = listOf(FormResult.W, FormResult.W, FormResult.D, FormResult.W, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/132.png"
        ),
        Team(
            id = "juv", nameAr = "يوفنتوس", nameEn = "Juventus",
            shortNameAr = "يوفنتوس", shortNameEn = "Juventus",
            countryAr = "إيطاليا", countryEn = "Italy", leagueId = "seriea",
            primaryColor = Color(0xFF111827), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFF9CA3AF),
            monogram = "J", crestStyle = CrestStyle.SHIELD, isTrending = true,
            stadiumAr = "أليانز ستاديوم", stadiumEn = "Allianz Stadium",
            coachAr = "تياغو موتا", coachEn = "Thiago Motta", founded = 1897,
            squadSize = 26, foreignPlayers = 16, averageAge = 25.1f, marketValue = "€610M",
            seasonGoals = 29, goalsConceded = 11, matchesPlayed = 16,
            penaltyGoals = 3, missedPenalties = 0, cleanSheets = 9,
            yellowCards = 26, redCards = 1, disallowedGoals = 2, ownGoals = 0, hitCrossbar = 4,
            lastFive = listOf(FormResult.W, FormResult.D, FormResult.W, FormResult.D, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/111.png"
        ),
        Team(
            id = "ben", nameAr = "بنفيكا", nameEn = "SL Benfica",
            shortNameAr = "بنفيكا", shortNameEn = "SL Benfica",
            countryAr = "البرتغال", countryEn = "Portugal", leagueId = "primeira",
            primaryColor = Color(0xFFD90012), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFFF59E0B),
            monogram = "SLB", crestStyle = CrestStyle.SHIELD, isTrending = false,
            stadiumAr = "النور", stadiumEn = "Estadio da Luz",
            coachAr = "برونو لاجي", coachEn = "Bruno Lage", founded = 1904,
            squadSize = 27, foreignPlayers = 15, averageAge = 24.9f, marketValue = "€370M",
            seasonGoals = 35, goalsConceded = 11, matchesPlayed = 15,
            penaltyGoals = 2, missedPenalties = 0, cleanSheets = 8,
            yellowCards = 24, redCards = 0, disallowedGoals = 1, ownGoals = 0, hitCrossbar = 5,
            lastFive = listOf(FormResult.W, FormResult.W, FormResult.W, FormResult.L, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/1929.png"
        ),
        Team(
            id = "por", nameAr = "بورتو", nameEn = "FC Porto",
            shortNameAr = "بورتو", shortNameEn = "FC Porto",
            countryAr = "البرتغال", countryEn = "Portugal", leagueId = "primeira",
            primaryColor = Color(0xFF003B7E), secondaryColor = Color(0xFFFFFFFF), accentColor = Color(0xFFD4AF37),
            monogram = "FCP", crestStyle = CrestStyle.CIRCLE, isTrending = false,
            stadiumAr = "الدراغاو", stadiumEn = "Estadio do Dragao",
            coachAr = "فيتور برونو", coachEn = "Vitor Bruno", founded = 1893,
            squadSize = 26, foreignPlayers = 14, averageAge = 24.7f, marketValue = "€335M",
            seasonGoals = 32, goalsConceded = 10, matchesPlayed = 15,
            penaltyGoals = 3, missedPenalties = 0, cleanSheets = 8,
            yellowCards = 26, redCards = 1, disallowedGoals = 1, ownGoals = 0, hitCrossbar = 3,
            lastFive = listOf(FormResult.W, FormResult.W, FormResult.D, FormResult.W, FormResult.W),
            logoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/437.png"
        )
    )

    val players: List<Player> = listOf(
        Player("p_vini", "فينيسيوس جونيور", "Vinicius Junior", "rm", 7, PlayerPositionGroup.ATTACKER,
            "جناح أيسر", "Left Wing", "🇧🇷", "البرازيل", "Brazil", 26, 73, 176, "€180M",
            17, 11, 8, 4, 0, 0, 5, 2, 0, "فلامنغو", "Flamengo", "2018-07-12", "2027-06", "€45M"),
        Player("p_mbappe", "كيليان مبابي", "Kylian Mbappé", "rm", 9, PlayerPositionGroup.ATTACKER,
            "مهاجم صريح", "Center Forward", "🇫🇷", "فرنسا", "France", 27, 75, 178, "€180M",
            18, 15, 4, 2, 0, 0, 6, 4, 1, "باريس سان جيرمان", "PSG", "2024-07-01", "2029-06", "Free"),
        Player("p_rodrygo", "رودريغو", "Rodrygo", "rm", 11, PlayerPositionGroup.ATTACKER,
            "جناح أيمن", "Right Wing", "🇧🇷", "البرازيل", "Brazil", 25, 64, 174, "€110M",
            16, 7, 5, 1, 0, 0, 2, 0, 0, "سانتوس", "Santos", "2019-07-01", "2028-06", "€45M"),
        Player("p_brahim", "إبراهيم دياز", "Brahim Diaz", "rm", 21, PlayerPositionGroup.ATTACKER,
            "جناح أيمن", "Right Wing", "🇲🇦", "المغرب", "Morocco", 26, 68, 171, "€45M",
            14, 5, 3, 1, 0, 0, 1, 0, 0, "مانشستر سيتي", "Man City", "2019-01-06", "2027-06", "€17M"),
        Player("p_valverde", "فيديريكو فالفيردي", "Federico Valverde", "rm", 8, PlayerPositionGroup.MIDFIELDER,
            "وسط محوري", "Central Midfielder", "🇺🇾", "أوروغواي", "Uruguay", 27, 78, 182, "€130M",
            18, 5, 4, 3, 0, 0, 3, 0, 0, "بينارول", "Penarol", "2016-07-22", "2029-06", "€5M"),
        Player("p_bellingham", "جود بيلينغهام", "Jude Bellingham", "rm", 5, PlayerPositionGroup.MIDFIELDER,
            "وسط مهاجم", "Attacking Mid", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", "إنجلترا", "England", 23, 75, 186, "€180M",
            17, 8, 6, 4, 0, 0, 4, 1, 0, "دورتموند", "Dortmund", "2023-06-14", "2029-06", "€103M"),
        Player("p_militao", "إيدير ميليتاو", "Eder Militao", "rm", 3, PlayerPositionGroup.DEFENDER,
            "قلب دفاع", "Center Back", "🇧🇷", "البرازيل", "Brazil", 28, 78, 186, "€60M",
            15, 1, 1, 3, 0, 0, 1, 0, 0, "بورتو", "FC Porto", "2019-07-01", "2028-06", "€50M"),
        Player("p_courtois", "تيبو كورتوا", "Thibaut Courtois", "rm", 1, PlayerPositionGroup.GOALKEEPER,
            "حارس مرمى", "Goalkeeper", "🇧🇪", "بلجيكا", "Belgium", 33, 96, 200, "€25M",
            17, 0, 0, 1, 0, 0, 2, 0, 0, "تشيلسي", "Chelsea", "2018-08-09", "2027-06", "€35M", isCaptain = true),
        Player("p_nico", "نيكو ويليامز", "Nico Williams", "bilbao", 10, PlayerPositionGroup.ATTACKER,
            "جناح أيسر", "Left Wing", "🇪🇸", "إسبانيا", "Spain", 24, 78, 181, "€70M",
            15, 5, 6, 2, 0, 0, 3, 0, 0, "أكاديمية بيلباو", "Athletic Youth", "2021-07-01", "2028-06", "Homegrown"),
        Player("p_inaki", "إيناكي ويليامز", "Iñaki Williams", "bilbao", 9, PlayerPositionGroup.ATTACKER,
            "مهاجم صريح", "Center Forward", "🇬🇭", "غانا", "Ghana", 31, 79, 186, "€25M",
            16, 7, 4, 2, 0, 0, 2, 1, 0, "أكاديمية بيلباو", "Athletic Youth", "2015-01-01", "2028-06", "Homegrown", isCaptain = true),
        Player("p_simon", "أوناي سيمون", "Unai Simón", "bilbao", 1, PlayerPositionGroup.GOALKEEPER,
            "حارس مرمى", "Goalkeeper", "🇪🇸", "إسبانيا", "Spain", 28, 88, 190, "€30M",
            16, 0, 0, 0, 0, 0, 1, 0, 0, "أكاديمية بيلباو", "Athletic Youth", "2018-07-01", "2029-06", "Homegrown"),
        Player("p_yamal", "لامين يامال", "Lamine Yamal", "fcb", 19, PlayerPositionGroup.ATTACKER,
            "جناح أيمن", "Right Wing", "🇪🇸", "إسبانيا", "Spain", 19, 72, 180, "€180M",
            17, 9, 11, 2, 0, 0, 6, 0, 0, "لا ماسيا", "La Masia", "2023-07-01", "2030-06", "Homegrown"),
        Player("p_lewa", "روبرت ليفاندوفسكي", "Robert Lewandowski", "fcb", 9, PlayerPositionGroup.ATTACKER,
            "مهاجم صريح", "Center Forward", "🇵🇱", "بولندا", "Poland", 37, 81, 185, "€15M",
            18, 16, 2, 1, 0, 0, 4, 3, 0, "بايرن ميونخ", "FC Bayern", "2022-07-19", "2027-06", "€45M"),
        Player("p_palmer", "كول بالمر", "Cole Palmer", "che", 20, PlayerPositionGroup.MIDFIELDER,
            "وسط مهاجم", "Attacking Mid", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", "إنجلترا", "England", 24, 74, 189, "€130M",
            16, 11, 7, 3, 0, 0, 5, 3, 0, "مانشستر سيتي", "Man City", "2023-09-01", "2033-06", "€47M"),
        Player("p_salah", "محمد صلاح", "Mohamed Salah", "liv", 11, PlayerPositionGroup.ATTACKER,
            "جناح أيمن", "Right Wing", "🇪🇬", "مصر", "Egypt", 34, 71, 175, "€55M",
            16, 14, 9, 1, 0, 0, 6, 3, 0, "روما", "AS Roma", "2017-06-22", "2027-06", "€42M"),
        Player("p_salem", "سالم الدوسري", "Salem Al-Dawsari", "hil", 29, PlayerPositionGroup.ATTACKER,
            "جناح أيسر", "Left Wing", "🇸🇦", "السعودية", "Saudi Arabia", 34, 72, 171, "€2M",
            15, 9, 7, 2, 0, 0, 5, 2, 0, "أكاديمية الهلال", "Al Hilal Youth", "2011-07-01", "2027-06", "Homegrown", isCaptain = true),
        Player("p_mitro", "ألكسندر ميتروفيتش", "Aleksandar Mitrović", "hil", 9, PlayerPositionGroup.ATTACKER,
            "مهاجم صريح", "Center Forward", "🇷🇸", "صربيا", "Serbia", 31, 90, 189, "€28M",
            15, 14, 3, 3, 0, 0, 4, 4, 0, "فولهام", "Fulham", "2023-08-19", "2027-06", "€52M"),
        Player("p_benzema", "كريم بنزيما", "Karim Benzema", "itt", 9, PlayerPositionGroup.ATTACKER,
            "مهاجم صريح", "Center Forward", "🇫🇷", "فرنسا", "France", 38, 81, 185, "€10M",
            14, 12, 5, 1, 0, 0, 4, 2, 0, "ريال مدريد", "Real Madrid", "2023-06-06", "2027-06", "Free", isCaptain = true)
    )

    private val bilbaoLineup = listOf(
        PitchPlayerNode("p_inaki", "ويليامز", "I. Williams", 9, "ST", 0.50f, 0.14f, isCaptain = true),
        PitchPlayerNode("p_nico", "ن. ويليامز", "N. Williams", 10, "LW", 0.18f, 0.30f),
        PitchPlayerNode(null, "سانسيت", "Sancet", 8, "CAM", 0.50f, 0.31f),
        PitchPlayerNode(null, "بيرينغير", "Berenguer", 7, "RW", 0.82f, 0.30f),
        PitchPlayerNode(null, "خورخي", "Jauregizar", 23, "CDM", 0.33f, 0.51f),
        PitchPlayerNode(null, "غالاريتا", "Galarreta", 16, "CDM", 0.67f, 0.51f),
        PitchPlayerNode(null, "بيرشيش", "Berchiche", 17, "LB", 0.13f, 0.71f),
        PitchPlayerNode(null, "لابورت", "Laporte", 14, "CB", 0.37f, 0.73f),
        PitchPlayerNode(null, "باريديس", "Paredes", 4, "CB", 0.63f, 0.73f),
        PitchPlayerNode(null, "أريسو", "Areso", 12, "RB", 0.87f, 0.71f),
        PitchPlayerNode("p_simon", "سيمون", "Simón", 1, "GK", 0.50f, 0.89f)
    )

    private val betisLineup = listOf(
        PitchPlayerNode(null, "هيرنانديز", "Hernandez", 19, "ST", 0.50f, 0.14f),
        PitchPlayerNode(null, "أبدي", "Ezzalzouli", 10, "LW", 0.18f, 0.30f),
        PitchPlayerNode(null, "إيسكو", "Isco", 22, "CAM", 0.50f, 0.31f, isCaptain = true),
        PitchPlayerNode(null, "فورنالس", "Fornals", 18, "RW", 0.82f, 0.30f),
        PitchPlayerNode(null, "كاردوسو", "Cardoso", 4, "CDM", 0.34f, 0.51f),
        PitchPlayerNode(null, "روكا", "Roca", 21, "CDM", 0.66f, 0.51f),
        PitchPlayerNode(null, "ميرندا", "Perraud", 15, "LB", 0.13f, 0.71f),
        PitchPlayerNode(null, "لورينتي", "Llorente", 3, "CB", 0.37f, 0.73f),
        PitchPlayerNode(null, "بارترا", "Bartra", 5, "CB", 0.63f, 0.73f),
        PitchPlayerNode(null, "بيليرين", "Bellerin", 2, "RB", 0.87f, 0.71f),
        PitchPlayerNode(null, "روي سيلفا", "Rui Silva", 1, "GK", 0.50f, 0.89f)
    )

    private val realMadridLineup = listOf(
        PitchPlayerNode("p_mbappe", "مبابي", "Mbappé", 9, "ST", 0.50f, 0.14f),
        PitchPlayerNode("p_vini", "فينيسيوس", "Vinicius", 7, "LW", 0.18f, 0.28f),
        PitchPlayerNode("p_bellingham", "بيلينغهام", "Bellingham", 5, "CAM", 0.50f, 0.32f),
        PitchPlayerNode("p_rodrygo", "رودريغو", "Rodrygo", 11, "RW", 0.82f, 0.28f),
        PitchPlayerNode("p_valverde", "فالفيردي", "Valverde", 8, "CM", 0.33f, 0.52f),
        PitchPlayerNode(null, "تشواميني", "Tchouameni", 14, "CDM", 0.67f, 0.52f),
        PitchPlayerNode(null, "ميندي", "Mendy", 23, "LB", 0.13f, 0.71f),
        PitchPlayerNode(null, "روديجر", "Rudiger", 22, "CB", 0.37f, 0.73f),
        PitchPlayerNode("p_militao", "ميليتاو", "Militao", 3, "CB", 0.63f, 0.73f),
        PitchPlayerNode(null, "كارفاخال", "Carvajal", 2, "RB", 0.87f, 0.71f),
        PitchPlayerNode("p_courtois", "كورتوا", "Courtois", 1, "GK", 0.50f, 0.89f, isCaptain = true)
    )

    private val barcelonaLineup = listOf(
        PitchPlayerNode("p_lewa", "ليفاندوفسكي", "Lewandowski", 9, "ST", 0.50f, 0.14f),
        PitchPlayerNode(null, "رافينيا", "Raphinha", 11, "LW", 0.18f, 0.29f, isCaptain = true),
        PitchPlayerNode(null, "أولمو", "Olmo", 20, "CAM", 0.50f, 0.32f),
        PitchPlayerNode("p_yamal", "يامال", "Yamal", 19, "RW", 0.82f, 0.29f),
        PitchPlayerNode(null, "بيدري", "Pedri", 8, "CM", 0.33f, 0.51f),
        PitchPlayerNode(null, "كاسادو", "Casado", 17, "CDM", 0.67f, 0.51f),
        PitchPlayerNode(null, "بالدي", "Balde", 3, "LB", 0.13f, 0.71f),
        PitchPlayerNode(null, "مارتينيز", "I. Martinez", 5, "CB", 0.37f, 0.73f),
        PitchPlayerNode(null, "كوبارسي", "Cubarsi", 2, "CB", 0.63f, 0.73f),
        PitchPlayerNode(null, "كوندي", "Kounde", 23, "RB", 0.87f, 0.71f),
        PitchPlayerNode(null, "تير شتيغن", "Ter Stegen", 1, "GK", 0.50f, 0.89f)
    )

    val matches: List<Match> = listOf(
        Match(
            id = "m_live_1", leagueId = "laliga", homeTeamId = "rm", awayTeamId = "fcb",
            dayOffset = 0, hour24 = 20, minute = 0, dateLabel = "2026-12-23",
            status = MatchStatus.LIVE, liveMinute = 67, homeScore = 2, awayScore = 1,
            roundAr = "الجولة 18 • كلاسيكو الأرض", roundEn = "Round 18 • El Clásico",
            stadiumAr = "سانتياغو برنابيو", stadiumEn = "Santiago Bernabeu",
            channels = listOf("beIN Sport 1" to "عصام الشوالي", "beIN 4K" to "حفيظ دراجي"),
            refereeAr = "خيسوس خيل مانزانو", refereeEn = "Jesus Gil Manzano",
            homeFormation = "4-2-3-1", awayFormation = "4-2-3-1",
            homeLineup = realMadridLineup, awayLineup = barcelonaLineup,
            events = listOf(
                MatchEvent(18, true, "goal", "كيليان مبابي", "Kylian Mbappé"),
                MatchEvent(41, false, "goal", "لامين يامال", "Lamine Yamal"),
                MatchEvent(54, true, "yellow", "جود بيلينغهام", "Jude Bellingham"),
                MatchEvent(67, true, "goal", "فينيسيوس جونيور", "Vinicius Junior")
            )
        ),
        Match(
            id = "m_bilbao_betis", leagueId = "laliga", homeTeamId = "bilbao", awayTeamId = "betis",
            dayOffset = 0, hour24 = 21, minute = 0, dateLabel = "2026-12-23",
            status = MatchStatus.UPCOMING, countdownSeconds = 10 * 3600 + 16 * 60 + 24,
            roundAr = "الجولة 17", roundEn = "Round 17",
            stadiumAr = "سان ماميس", stadiumEn = "San Mames",
            channels = listOf("beIN Sport 2" to "باسم الزير"),
            refereeAr = "خيسوس خيل", refereeEn = "Jesus Gil",
            homeFormation = "4-2-3-1", awayFormation = "4-2-3-1",
            homeLineup = bilbaoLineup, awayLineup = betisLineup
        ),
        Match(
            id = "m_chelsea_villa", leagueId = "epl", homeTeamId = "che", awayTeamId = "avl",
            dayOffset = 0, hour24 = 21, minute = 0, dateLabel = "2026-12-23",
            status = MatchStatus.UPCOMING, countdownSeconds = 10 * 3600 + 16 * 60 + 14,
            roundAr = "الجولة 16", roundEn = "Round 16",
            stadiumAr = "ستامفورد بريدج", stadiumEn = "Stamford Bridge",
            channels = listOf("beIN Sport 1" to "حفيظ دراجي", "beIN 4K" to "حفيظ دراجي"),
            refereeAr = "جون بروكس", refereeEn = "John Brooks",
            homeFormation = "4-2-3-1", awayFormation = "4-4-2",
            homeLineup = bilbaoLineup, awayLineup = betisLineup
        ),
        Match(
            id = "m_liv_ars", leagueId = "epl", homeTeamId = "liv", awayTeamId = "ars",
            dayOffset = 0, hour24 = 18, minute = 30, dateLabel = "2026-12-23",
            status = MatchStatus.LIVE, liveMinute = 34, homeScore = 1, awayScore = 0,
            roundAr = "الجولة 16", roundEn = "Round 16",
            stadiumAr = "أنفيلد", stadiumEn = "Anfield",
            channels = listOf("beIN Sport 2" to "خليل البلوشي"),
            refereeAr = "أنتوني تايلور", refereeEn = "Anthony Taylor",
            homeFormation = "4-3-3", awayFormation = "4-3-3",
            homeLineup = realMadridLineup, awayLineup = barcelonaLineup,
            events = listOf(MatchEvent(24, true, "goal", "محمد صلاح", "Mohamed Salah"))
        ),
        Match(
            id = "m_riy_hil", leagueId = "spl", homeTeamId = "riy", awayTeamId = "hil",
            dayOffset = 0, hour24 = 15, minute = 45, dateLabel = "2026-12-23",
            status = MatchStatus.FINISHED, homeScore = 0, awayScore = 3,
            roundAr = "الجولة 15", roundEn = "Round 15",
            stadiumAr = "استاد الأمير فيصل بن فهد", stadiumEn = "Prince Faisal Stadium",
            channels = listOf("SSC 1 HD" to "فهد العتيبي"),
            refereeAr = "خالد الطريس", refereeEn = "Khalid Al-Turais",
            homeFormation = "4-4-2", awayFormation = "4-2-3-1",
            homeLineup = betisLineup, awayLineup = realMadridLineup,
            events = listOf(
                MatchEvent(14, false, "goal", "ميتروفيتش", "Mitrović"),
                MatchEvent(49, false, "goal", "سالم الدوسري", "Salem Al-Dawsari"),
                MatchEvent(81, false, "goal", "ميتروفيتش", "Mitrović")
            )
        ),
        Match(
            id = "m_itt_sha", leagueId = "spl", homeTeamId = "itt", awayTeamId = "sha",
            dayOffset = 0, hour24 = 18, minute = 0, dateLabel = "2026-12-23",
            status = MatchStatus.UPCOMING, countdownSeconds = 6 * 3600 + 25 * 60 + 10,
            roundAr = "الجولة 15", roundEn = "Round 15",
            stadiumAr = "الجوهرة المشعة", stadiumEn = "King Abdullah Sports City",
            channels = listOf("SSC EXTRA 1" to "فارس عوض"),
            refereeAr = "محمد الهويش", refereeEn = "Mohammed Al-Hoaish",
            homeFormation = "4-2-3-1", awayFormation = "4-3-3",
            homeLineup = realMadridLineup, awayLineup = betisLineup
        ),
        Match(
            id = "m_ben_por", leagueId = "primeira", homeTeamId = "ben", awayTeamId = "por",
            dayOffset = 0, hour24 = 21, minute = 45, dateLabel = "2026-12-23",
            status = MatchStatus.UPCOMING, countdownSeconds = 11 * 3600 + 5 * 60 + 30,
            roundAr = "الجولة 15 • الكلاسيكو البرتغالي", roundEn = "Round 15 • O Clássico",
            stadiumAr = "ملعب النور", stadiumEn = "Estadio da Luz",
            channels = listOf("SSC 2 HD" to "رؤوف خليف"),
            refereeAr = "آرتور سواريس", refereeEn = "Artur Soares",
            homeFormation = "4-2-3-1", awayFormation = "4-3-3",
            homeLineup = bilbaoLineup, awayLineup = barcelonaLineup
        ),
        Match(
            id = "m_ucl_1", leagueId = "ucl", homeTeamId = "bay", awayTeamId = "juv",
            dayOffset = 1, hour24 = 22, minute = 0, dateLabel = "2026-12-24",
            status = MatchStatus.UPCOMING, countdownSeconds = 35 * 3600,
            roundAr = "الجولة 6 • مرحلة الدوري", roundEn = "Matchday 6 • League Phase",
            stadiumAr = "أليانز أرينا", stadiumEn = "Allianz Arena",
            channels = listOf("beIN Sport 1" to "عصام الشوالي"),
            refereeAr = "كليمون توربان", refereeEn = "Clement Turpin",
            homeFormation = "4-2-3-1", awayFormation = "4-2-3-1",
            homeLineup = realMadridLineup, awayLineup = bilbaoLineup
        ),
        Match(
            id = "m_mci_mun", leagueId = "epl", homeTeamId = "mci", awayTeamId = "mun",
            dayOffset = 1, hour24 = 19, minute = 30, dateLabel = "2026-12-24",
            status = MatchStatus.UPCOMING, countdownSeconds = 32 * 3600,
            roundAr = "الجولة 17 • ديربي مانشستر", roundEn = "Round 17 • Manchester Derby",
            stadiumAr = "الاتحاد", stadiumEn = "Etihad Stadium",
            channels = listOf("beIN Sport 1" to "حفيظ دراجي"),
            refereeAr = "مايكل أوليفر", refereeEn = "Michael Oliver",
            homeFormation = "4-1-4-1", awayFormation = "3-4-2-1",
            homeLineup = barcelonaLineup, awayLineup = betisLineup
        ),
        Match(
            id = "m_atm_rm", leagueId = "laliga", homeTeamId = "atm", awayTeamId = "rm",
            dayOffset = -1, hour24 = 21, minute = 0, dateLabel = "2026-12-22",
            status = MatchStatus.FINISHED, homeScore = 1, awayScore = 2,
            roundAr = "الجولة 17 • ديربي مدريد", roundEn = "Round 17 • Madrid Derby",
            stadiumAr = "ميتروبوليتانو", stadiumEn = "Metropolitano",
            channels = listOf("beIN Sport 1" to "عصام الشوالي"),
            refereeAr = "هيرنانديز هيرنانديز", refereeEn = "Hernandez Hernandez",
            homeFormation = "4-4-2", awayFormation = "4-3-3",
            homeLineup = betisLineup, awayLineup = realMadridLineup
        ),
        Match(
            id = "m_juv_bay_prev", leagueId = "seriea", homeTeamId = "juv", awayTeamId = "bilbao",
            dayOffset = -1, hour24 = 19, minute = 0, dateLabel = "2026-12-22",
            status = MatchStatus.FINISHED, homeScore = 2, awayScore = 0,
            roundAr = "ودية دولية", roundEn = "Friendly",
            stadiumAr = "أليانز ستاديوم", stadiumEn = "Allianz Stadium",
            channels = listOf("AD Sports 1" to "عامر عبدالله"),
            refereeAr = "دانييلي أورساتو", refereeEn = "Daniele Orsato",
            homeFormation = "4-2-3-1", awayFormation = "4-2-3-1",
            homeLineup = bilbaoLineup, awayLineup = betisLineup
        )
    )

    val standingsByLeague: Map<String, List<StandingRow>> = mapOf(
        "laliga" to listOf(
            StandingRow(1, "rm", 18, 13, 3, 2, 47, 14, 42, "ucl"),
            StandingRow(2, "fcb", 18, 13, 2, 3, 51, 17, 41, "ucl"),
            StandingRow(3, "atm", 18, 12, 4, 2, 34, 13, 40, "ucl"),
            StandingRow(4, "bilbao", 17, 10, 4, 3, 29, 18, 34, "ucl"),
            StandingRow(5, "betis", 17, 8, 5, 4, 25, 20, 29, "uel")
        ),
        "epl" to listOf(
            StandingRow(1, "liv", 16, 12, 3, 1, 41, 12, 39, "ucl"),
            StandingRow(2, "che", 16, 10, 4, 2, 38, 19, 34, "ucl"),
            StandingRow(3, "ars", 16, 9, 5, 2, 35, 14, 32, "ucl"),
            StandingRow(4, "mci", 16, 9, 3, 4, 36, 18, 30, "ucl"),
            StandingRow(5, "avl", 16, 8, 4, 4, 29, 21, 28, "uel"),
            StandingRow(6, "mun", 16, 7, 4, 5, 27, 21, 25, "none")
        ),
        "spl" to listOf(
            StandingRow(1, "hil", 15, 13, 2, 0, 42, 11, 41, "ucl"),
            StandingRow(2, "itt", 15, 12, 2, 1, 37, 13, 38, "ucl"),
            StandingRow(3, "sha", 15, 8, 3, 4, 23, 15, 27, "uel"),
            StandingRow(4, "riy", 15, 5, 4, 6, 18, 22, 19, "none")
        ),
        "ucl" to listOf(
            StandingRow(1, "liv", 6, 6, 0, 0, 18, 3, 18, "ucl"),
            StandingRow(2, "fcb", 6, 5, 0, 1, 21, 7, 15, "ucl"),
            StandingRow(3, "bay", 6, 5, 0, 1, 17, 6, 15, "ucl"),
            StandingRow(4, "rm", 6, 4, 1, 1, 16, 8, 13, "ucl"),
            StandingRow(5, "juv", 6, 4, 1, 1, 12, 5, 13, "uel"),
            StandingRow(6, "ars", 6, 4, 1, 1, 11, 4, 13, "uel"),
            StandingRow(7, "ben", 6, 3, 1, 2, 10, 7, 10, "uel")
        ),
        "seriea" to listOf(
            StandingRow(1, "juv", 16, 10, 5, 1, 29, 11, 35, "ucl")
        ),
        "bundes" to listOf(
            StandingRow(1, "bay", 15, 12, 2, 1, 46, 12, 38, "ucl")
        ),
        "primeira" to listOf(
            StandingRow(1, "ben", 15, 12, 1, 2, 35, 11, 37, "ucl"),
            StandingRow(2, "por", 15, 11, 2, 2, 32, 10, 35, "ucl")
        )
    )

    val scorersByLeague: Map<String, List<ScorerStat>> = mapOf(
        "laliga" to listOf(
            ScorerStat(1, "p_lewa", "روبرت ليفاندوفسكي", "R. Lewandowski", "fcb", 16),
            ScorerStat(2, "p_mbappe", "كيليان مبابي", "K. Mbappé", "rm", 15),
            ScorerStat(3, "p_vini", "فينيسيوس جونيور", "Vinicius Jr", "rm", 11),
            ScorerStat(4, "p_yamal", "لامين يامال", "Lamine Yamal", "fcb", 9),
            ScorerStat(5, "p_inaki", "إيناكي ويليامز", "Iñaki Williams", "bilbao", 7)
        ),
        "epl" to listOf(
            ScorerStat(1, "p_salah", "محمد صلاح", "Mohamed Salah", "liv", 14),
            ScorerStat(2, "p_palmer", "كول بالمر", "Cole Palmer", "che", 11),
            ScorerStat(3, null, "إيرلينغ هالاند", "Erling Haaland", "mci", 13),
            ScorerStat(4, null, "أولي واتكينز", "Ollie Watkins", "avl", 8)
        ),
        "spl" to listOf(
            ScorerStat(1, "p_mitro", "ألكسندر ميتروفيتش", "A. Mitrović", "hil", 14),
            ScorerStat(2, "p_benzema", "كريم بنزيما", "K. Benzema", "itt", 12),
            ScorerStat(3, "p_salem", "سالم الدوسري", "Salem Al-Dawsari", "hil", 9)
        )
    )

    val assistsByLeague: Map<String, List<ScorerStat>> = mapOf(
        "laliga" to listOf(
            ScorerStat(1, "p_yamal", "لامين يامال", "Lamine Yamal", "fcb", 11),
            ScorerStat(2, "p_vini", "فينيسيوس جونيور", "Vinicius Jr", "rm", 8),
            ScorerStat(3, "p_bellingham", "جود بيلينغهام", "Jude Bellingham", "rm", 6),
            ScorerStat(4, "p_nico", "نيكو ويليامز", "Nico Williams", "bilbao", 6)
        ),
        "epl" to listOf(
            ScorerStat(1, "p_salah", "محمد صلاح", "Mohamed Salah", "liv", 9),
            ScorerStat(2, "p_palmer", "كول بالمر", "Cole Palmer", "che", 7)
        ),
        "spl" to listOf(
            ScorerStat(1, "p_salem", "سالم الدوسري", "Salem Al-Dawsari", "hil", 7),
            ScorerStat(2, "p_benzema", "كريم بنزيما", "K. Benzema", "itt", 5)
        )
    )

    val newsArticles: List<NewsArticle> = listOf(
        NewsArticle(
            id = "n_1",
            titleAr = "قمة كلاسيكو نارية في البرنابيو.. ريال مدريد يقلب الطاولة وسط أجواء مشحونة",
            titleEn = "Fiery El Clásico at Bernabeu as Real Madrid storm ahead under floodlights",
            summaryAr = "تغطية حصرية لأبرز لقطات الكلاسيكو وتصريحات المدربين بعد هدف فينيسيوس الحاسم.",
            summaryEn = "Exclusive tactical reaction and key moments after Vinicius Jr strikes decisively.",
            bodyAr = "شهد ملعب سانتياغو برنابيو واحدة من أكثر ليالي الدوري الإسباني إثارة هذا الموسم، حيث نجح ريال مدريد في فرض إيقاعه الهجومي العالي منذ البداية بفضل تحركات مبابي وفينيسيوس جونيور على الأطراف.\n\nمن جانبه اعتمد برشلونة على السرعة والتحول المباشر عبر لامين يامال الذي سجل هدف التعادل ببراعة قبل أن يعود أصحاب الأرض لتسجيل هدف التقدم وسط أهازيج أكثر من 80 ألف متفرج.",
            bodyEn = "The Santiago Bernabeu witnessed one of the most electrifying nights of the LaLiga season as Real Madrid pushed an aggressive high press led by Mbappé and Vinicius Junior on the flanks.\n\nBarcelona responded swiftly through Lamine Yamal's clinical finish before the hosts struck back decisively in front of 80,000 roaring supporters.",
            timeAgoAr = "منذ 15 دقيقة", timeAgoEn = "15m ago",
            category = "matches", teamIds = listOf("rm", "fcb"),
            imageRes = R.drawable.img_news_hero_1798042454973, isHero = true
        ),
        NewsArticle(
            id = "n_2",
            titleAr = "بايرن ميونخ يجهز عرضاً رسمياً جديداً لتعزيز خط الهجوم في يناير",
            titleEn = "Bayern Munich prepare new official bid to sign attacking sensation",
            summaryAr = "تقارير أوروبية تؤكد تحرك الإدارة البافارية لحسم صفقة الشتاء قبل المنافسين.",
            summaryEn = "European sources report Bavaria executives moving fast ahead of Premier League rivals.",
            bodyAr = "كشفت مصادر مقربة من نادي بايرن ميونخ أن الإدارة الرياضية وضعت ميزانية خاصة لإبرام صفقة هجومية قوية خلال فترة الانتقالات الشتوية المقبلة.\n\nويأتي هذا التحرك في ظل رغبة الجهاز الفني في تعميق الخيارات التكتيكية قبل انطلاق الأدوار الإقصائية لدوري أبطال أوروبا.",
            bodyEn = "Sources close to Bayern Munich confirm the sporting board has allocated fresh budget for a marquee attacking signing in the upcoming January transfer window to deepen their squad ahead of the Champions League knockouts.",
            timeAgoAr = "منذ ساعتين", timeAgoEn = "2h ago",
            category = "transfers", teamIds = listOf("bay", "che"),
            imageRes = R.drawable.img_news_transfer_1798042456046
        ),
        NewsArticle(
            id = "n_3",
            titleAr = "تحليل فني: كيف فرض الهلال سيطرته المطلقة في دوري روشن هذا الموسم؟",
            titleEn = "Tactical Analysis: How Al Hilal dominate transitions in the Saudi Pro League",
            summaryAr = "أرقام استثنائية في الضغط العالي والتسديد داخل المنطقة تمنح الهلال الصدارة.",
            summaryEn = "Elite high-press numbers and box dominance keep Al Hilal unbeaten at the top.",
            bodyAr = "يواصل نادي الهلال تقديم عروض كروية استثنائية على مستوى الفاعلية الهجومية والانضباط الدفاعي، مسجلاً 42 هدفاً في 15 مباراة فقط دون أي خسارة.\n\nويبرز دور سالم الدوسري وميتروفيتش في إنهاء الهجمات المرتدة السريعة واستغلال الكرات العرضية الدقيقة.",
            bodyEn = "Al Hilal continue to set the benchmark with 42 goals across 15 unbeaten matches, combining ruthless high pressing with pinpoint box movement led by Salem Al-Dawsari and Aleksandar Mitrović.",
            timeAgoAr = "منذ 4 ساعات", timeAgoEn = "4h ago",
            category = "analysis", teamIds = listOf("hil", "itt"),
            imageRes = R.drawable.img_news_match_1798042454959
        ),
        NewsArticle(
            id = "n_4",
            titleAr = "صراع أوروبي ثلاثي بين ريال مدريد وبرشلونة وتشيلسي على موهبة الوسط الصاعدة",
            titleEn = "Real Madrid, FC Barcelona and Chelsea compete for rising midfield gem",
            summaryAr = "كشافة الأندية الكبرى يتابعون تألق اللاعب الشاب أسبوعياً تمهيداً لمفاوضات الصيف.",
            summaryEn = "Top European scouts are monitoring the breakout talent closely ahead of summer talks.",
            bodyAr = "اشتدت المنافسة بين أندية القمة في إسبانيا وإنجلترا للتعاقد مع أحد أبرز المواهب الشابة في ملاعب أوروبا خلال الموسم الحالي، مع توقعات بارتفاع قيمته السوقية بشكل كبير.",
            bodyEn = "Competition is heating up across Spain and England for one of Europe's brightest midfield prospects, whose valuation continues to climb with every standout performance.",
            timeAgoAr = "منذ 14 ساعة", timeAgoEn = "14h ago",
            category = "transfers", teamIds = listOf("rm", "fcb", "che"),
            imageRes = R.drawable.img_news_transfer_1798042456046
        ),
        NewsArticle(
            id = "n_5",
            titleAr = "محمد صلاح يواصل تحطيم الأرقام القياسية مع ليفربول في البريميرليغ",
            titleEn = "Mohamed Salah keeps shattering Premier League records with Liverpool",
            summaryAr = "مساهمات تهديفية حاسمة تقود الريدز لاعتلاء قمة الدوري الإنجليزي بفارق مريح.",
            summaryEn = "Relentless goal contributions lift Liverpool clear at the summit of the table.",
            bodyAr = "بتسجيله 14 هدفاً وصناعة 9 تمريرات حاسمة حتى الجولة السادسة عشرة، يثبت النجم المصري محمد صلاح مجدداً أنه الرقم الأصعب في الدوري الإنجليزي الممتاز هذا الموسم.",
            bodyEn = "With 14 goals and 9 assists through 16 matches, Mohamed Salah continues to dictate the title race with world-class consistency in the final third.",
            timeAgoAr = "منذ يوم", timeAgoEn = "1d ago",
            category = "matches", teamIds = listOf("liv", "ars"),
            imageRes = R.drawable.img_news_hero_1798042454973
        )
    )

    val transfers: List<TransferItem> = listOf(
        TransferItem("tr_1", "كيليان مبابي", "Kylian Mbappé", "mun", "rm", "Free", "2026-07-01", true, "2029"),
        TransferItem("tr_2", "نيكو ويليامز", "Nico Williams", "bilbao", "fcb", "€58M", "متوقع • يناير", false, "2030"),
        TransferItem("tr_3", "ألفونسو ديفيز", "Alphonso Davies", "bay", "rm", "€35M", "شائعات نشطة", false, "2030"),
        TransferItem("tr_4", "ميتروفيتش", "Aleksandar Mitrović", "che", "hil", "€52M", "2026-08-19", true, "2027"),
        TransferItem("tr_5", "كول بالمر", "Cole Palmer", "mci", "che", "€47M", "2026-09-01", true, "2033"),
        TransferItem("tr_6", "غوستو", "Malo Gusto", "che", "mun", "€40M", "محادثات أولية", false, "2029")
    )

    val contestants: List<Contestant> = listOf(
        Contestant("c1", "Youyou Ben", 600, Color(0xFF0FA391)),
        Contestant("c2", "Kareem Mohamed", 590, Color(0xFFBE185D)),
        Contestant("c3", "أشرف سامر", 590, Color(0xFF3B82F6)),
        Contestant("c4", "موسى كوسين", 585, Color(0xFF6B4C9A)),
        Contestant("c5", "Yahya Afif", 585, Color(0xFFF97316)),
        Contestant("c6", "بشير بن علي", 580, Color(0xFF0D9488)),
        Contestant("c7", "You Nes FCB", 575, Color(0xFF64748B)),
        Contestant("c8", "أحمد طارق", 570, Color(0xFF1D4ED8))
    )

    val initialComments: List<FanComment> = listOf(
        FanComment("cm1", "m_live_1", "خالد المدريدي", "مباراة خيالية! هدف فينيسيوس غير مجرى الكلاسيكو 🔥",
            "Unreal match! That Vinicius strike completely flipped El Clásico 🔥", "منذ 3 د", "3m ago", 42),
        FanComment("cm2", "m_live_1", "سارة الكتالونية", "يامال يقدم أداءً مذهلاً رغم الضغط، ما زال هناك وقت للتعادل",
            "Yamal looks unstoppable out there, still plenty of time to equalize!", "منذ 7 د", "7m ago", 29),
        FanComment("cm3", "m_bilbao_betis", "يوسف العتيبي", "أتوقع فوز بيلباو 2-1 في سان ماميس",
            "Predicting 2-1 Bilbao at San Mames tonight", "منذ 20 د", "20m ago", 14)
    )

    private val dynamicTeams = java.util.concurrent.ConcurrentHashMap<String, Team>()

    fun registerDynamicTeam(
        id: String,
        name: String,
        shortName: String,
        monogram: String,
        league: League,
        logoUrl: String?,
        primaryColor: Color = league.primaryColor,
        nameAr: String = name,
        nameEn: String = name,
        shortNameAr: String = shortName,
        shortNameEn: String = shortName
    ): Team {
        val normalized = nameEn.lowercase().replace("fc ", "").replace(" cf", "").replace(" de ", " ").trim()
        val seededMatch = teams.find { t ->
            val tNorm = t.nameEn.lowercase().replace("fc ", "").replace(" cf", "").replace(" de ", " ").trim()
            t.id == id || tNorm == normalized || t.shortNameEn.equals(shortNameEn, ignoreCase = true)
        }
        val team = if (seededMatch != null) {
            seededMatch.copy(
                id = id,
                logoUrl = logoUrl?.takeIf { it.isNotBlank() } ?: seededMatch.logoUrl
            )
        } else {
            Team(
                id = id,
                nameAr = nameAr,
                nameEn = nameEn,
                shortNameAr = shortNameAr,
                shortNameEn = shortNameEn,
                countryAr = league.countryAr,
                countryEn = league.countryEn,
                leagueId = league.id,
                primaryColor = primaryColor,
                secondaryColor = league.secondaryColor,
                accentColor = Color.White,
                monogram = monogram.take(3).ifBlank { "FC" },
                crestStyle = CrestStyle.CIRCLE,
                isTrending = false,
                stadiumAr = league.countryAr,
                stadiumEn = league.countryEn,
                coachAr = "المدير الفني",
                coachEn = "Head Coach",
                founded = 1900,
                squadSize = 25,
                foreignPlayers = 10,
                averageAge = 26.0f,
                marketValue = "—",
                seasonGoals = 0,
                goalsConceded = 0,
                matchesPlayed = 0,
                penaltyGoals = 0,
                missedPenalties = 0,
                cleanSheets = 0,
                yellowCards = 0,
                redCards = 0,
                disallowedGoals = 0,
                ownGoals = 0,
                hitCrossbar = 0,
                lastFive = listOf(FormResult.W, FormResult.D, FormResult.W, FormResult.L, FormResult.W),
                logoUrl = logoUrl?.takeIf { it.isNotBlank() }
            )
        }
        dynamicTeams[id] = team
        return team
    }

    fun leagueById(id: String): League = leagues.find { it.id == id } ?: leagues.first()
    fun teamById(id: String): Team = dynamicTeams[id] ?: teams.find { it.id == id } ?: teams.first()
    fun allKnownTeams(): List<Team> = (dynamicTeams.values + teams).distinctBy { it.nameEn.lowercase() }
    fun dynamicTeamsSnapshot(): List<Team> = dynamicTeams.values.toList()
    fun restoreDynamicTeam(team: Team) { dynamicTeams[team.id] = team }
    fun playerById(id: String): Player = players.find { it.id == id } ?: players.first()
    fun matchById(id: String): Match = matches.find { it.id == id } ?: matches.first()
    fun playersForTeam(teamId: String): List<Player> = players.filter { it.teamId == teamId }
    fun matchesForTeam(teamId: String): List<Match> = matches.filter { it.homeTeamId == teamId || it.awayTeamId == teamId }
    fun matchesForLeague(leagueId: String): List<Match> = matches.filter { it.leagueId == leagueId }
}
