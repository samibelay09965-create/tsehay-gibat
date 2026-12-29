package com.example.data

object CurriculumCatalog {

    val defaultTextbooks: List<Textbook> = listOf(
        Textbook(
            id = "builtin_amharic_7",
            title = "አማርኛ — 7ኛ ክፍል",
            subject = "አማርኛ",
            educationLevel = "primary",
            grade = 7,
            description = "ንባብ፣ ሰዋሰው፣ ድርሰት እና የቃላት እውቀት ለሰባተኛ ክፍል ተማሪዎች።",
            chapterCount = 4,
            fileSizeKb = 2450,
            accentColorHex = "#1B3E37",
            uploadedBy = "tsehay_gibat_school",
            published = true,
            contentSummary = """
## ምዕራፍ 1፡ የንባብ ክህሎት እና ግንዛቤ
ንባብ የእውቀት ሁሉ መሰረት ነው። አንድን ጽሁፍ በሚገባ ለመረዳት መጀመሪያ ርዕሱን ማየት፣ ዋናውን ሀሳብ መለየት እና አዳዲስ ቃላትን ከአውዱ መገመት አስፈላጊ ነው።
• ቅድመ-ንባብ፡ ስለ ርዕሱ የሚያውቁትን ያስቡ።
• ጊዜ-ንባብ፡ ዋና ዋና ነጥቦችን በማስታወሻ ይያዙ።
• ድህረ-ንባብ፡ የተማሩትን በራስዎ ቃላት ያብራሩ።

## ምዕራፍ 2፡ ሰዋሰው — ባለቤት እና ማሰሪያ አንቀጽ
በአማርኛ ዓረፍተ ነገር ውስጥ ባለቤት ድርጊቱን የሚፈጽመው አካል ሲሆን ማሰሪያ አንቀጽ ደግሞ ስለ ባለቤቱ የሚነገረውን ድርጊት ወይም ሁኔታ ያሳያል።
ምሳሌ፡ «አበበ መጽሐፍ ያነባል።»
• ባለቤት፡ አበበ
• ማሰሪያ አንቀጽ፡ ያነባል

## ምዕራፍ 3፡ ድርሰት አጻጻፍ
ጥሩ ድርሰት ሶስት ዋና ክፍሎች አሉት፡ መግቢያ፣ ዋና አካል እና ማጠቃለያ። እያንዳንዱ አንቀጽ አንድ ዋና ሀሳብ ብቻ መያዝ አለበት።

## ምዕራፍ 4፡ የንግግር እና የማዳመጥ ጥበብ
በክፍል ውስጥ ሀሳብዎን በግልፅ ለማቅረብ ድምጽዎን በተመጣጠነ ሁኔታ መጠቀም እና ሌሎች ሲናገሩ በትኩረት ማዳመጥ አስፈላጊ ነው።
            """.trimIndent(),
        ),
        Textbook(
            id = "builtin_english_7",
            title = "English — Grade 7",
            subject = "English",
            educationLevel = "primary",
            grade = 7,
            description = "Reading comprehension, grammar, vocabulary, and writing practice for Grade 7.",
            chapterCount = 4,
            fileSizeKb = 2890,
            accentColorHex = "#2A6B5C",
            uploadedBy = "tsehay_gibat_school",
            published = true,
            contentSummary = """
## Unit 1: Living in Rural and Urban Areas
Ethiopia has diverse communities in both rural villages and growing cities. Read carefully to compare daily life, agriculture, schools, and local markets.
Key Vocabulary: community, agriculture, infrastructure, environment.

## Unit 2: Present Simple & Present Continuous
• Present Simple: used for habits and facts. ("She reads every evening.")
• Present Continuous: used for actions happening right now. ("They are studying in the library.")

## Unit 3: Road Safety
Always look both ways before crossing, use pedestrian crossings, and obey traffic signals. Modal verbs like "must", "should", and "must not" help us give clear safety rules.

## Unit 4: Writing a Friendly Letter
Include five parts: Address & Date, Greeting ("Dear ..."), Body paragraphs, Closing ("Yours sincerely,"), and your Signature.
            """.trimIndent(),
        ),
        Textbook(
            id = "builtin_math_7",
            title = "ሒሳብ (Mathematics) — 7ኛ ክፍል",
            subject = "ሒሳብ",
            educationLevel = "primary",
            grade = 7,
            description = "ኢንቲጀሮች፣ ሬሾና ፕሮፖርሽን፣ እኩልታዎች እና መሰረታዊ ጂኦሜትሪ።",
            chapterCount = 4,
            fileSizeKb = 3120,
            accentColorHex = "#C27214",
            uploadedBy = "tsehay_gibat_school",
            published = true,
            contentSummary = """
## ምዕራፍ 1፡ መሰረታዊ የስብስብ ፅንሰ-ሀሳብ (Sets)
ስብስብ ማለት በግልፅ የተለዩ ነገሮች ጥርቅም ነው። አባል መሆኑን በ ∈ እና አለመሆኑን በ ∉ እንገልፃለን።

## ምዕራፍ 2፡ ኢንቲጀሮች (Integers)
ኢንቲጀሮች አዎንታዊ ቁጥሮችን፣ አሉታዊ ቁጥሮችን እና ዜሮን ያካትታሉ፡ {..., -3, -2, -1, 0, 1, 2, 3, ...}።
• ሁለት አሉታዊ ቁጥሮች ሲባዙ አዎንታዊ ይሰጣሉ።
• (-4) + 7 = 3

## ምዕራፍ 3፡ መስመራዊ እኩልታዎች (Linear Equations)
እኩልታ ለመፍታት በሁለቱም ጎን ተመሳሳይ ስራ እንሰራለን።
ምሳሌ፡ 2x + 4 = 10 → 2x = 6 → x = 3

## ምዕራፍ 4፡ ሬሾ፣ ፕሮፖርሽን እና መቶኛ (Percentage)
መቶኛ ማለት ከመቶ ውስጥ ማለት ነው። 25% = 25/100 = 1/4 = 0.25።
            """.trimIndent(),
        ),
        Textbook(
            id = "builtin_science_7",
            title = "አጠቃላይ ሳይንስ — 7ኛ ክፍል",
            subject = "ሳይንስ",
            educationLevel = "primary",
            grade = 7,
            description = "መሰረታዊ የሳይንስ ምርመራ፣ ሕይወት ያላቸው ነገሮች፣ ጉልበት እና ቁስ አካል (Matter)።",
            chapterCount = 4,
            fileSizeKb = 3400,
            accentColorHex = "#B85A3A",
            uploadedBy = "tsehay_gibat_school",
            published = true,
            contentSummary = """
## ምዕራፍ 1፡ መሰረታዊ የሳይንስ ፅንሰ-ሀሳብ
ሳይንስ ተፈጥሮን በምልከታ፣ በመላምት እና በሙከራ የምናጠናበት ዘዴ ነው።

## ምዕራፍ 2፡ ቁስ አካል (Matter)
ቦታ የሚይዝ እና ክብደት ያለው ማንኛውም ነገር ቁስ አካል ይባላል። ሶስት ዋና ሁኔታዎች አሉት፡ ጠጣር (Solid)፣ ፈሳሽ (Liquid) እና ጋዝ (Gas)።

## ምዕራፍ 3፡ ሕዋስ — የሕይወት መሰረት (Cells)
ሁሉም ሕይወት ያላቸው ፍጥረታት ከሕዋሳት የተሰሩ ናቸው። የእፅዋት ሕዋስ የሕዋስ ግድግዳ (Cell wall) እና ክሎሮፕላስት አለው።

## ምዕራፍ 4፡ ጉልበት እና እንቅስቃሴ (Energy & Force)
ጉልበት ስራ የመስራት ችሎታ ነው። ጉልበት አይፈጠርም አይጠፋም ነገር ግን ከአንድ ቅርፅ ወደ ሌላ ይቀየራል።
            """.trimIndent(),
        ),
        Textbook(
            id = "builtin_social_7",
            title = "ማህበራዊ ጥናት — 7ኛ ክፍል",
            subject = "ማህበራዊ ጥናት",
            educationLevel = "primary",
            grade = 7,
            description = "የኢትዮጵያ መልክዓ ምድር፣ ታሪክ፣ ባህል እና የተፈጥሮ ሀብት ጥበቃ።",
            chapterCount = 3,
            fileSizeKb = 2180,
            accentColorHex = "#3E5F73",
            uploadedBy = "tsehay_gibat_school",
            published = true,
            contentSummary = """
## ምዕራፍ 1፡ የምስራቅ አፍሪካ መልክዓ ምድር
ኢትዮጵያ በምስራቅ አፍሪካ ትገኛለች። ከፍተኛ ተራራማ ቦታዎች፣ ስምጥ ሸለቆ እና ሰፊ ወንዞች አሏት።

## ምዕራፍ 2፡ የሰው ልጅ ዝግመተ ለውጥ እና ቅርሶች
ኢትዮጵያ የሰው ዘር መገኛ እና የጥንታዊ ቅርሶች ባለቤት ናት። ሉሲ (ድንቅነሽ) ከታላላቅ ግኝቶች አንዷ ናት።

## ምዕራፍ 3፡ የተፈጥሮ ሀብት ጥበቃ
ደኖችን መትከል፣ አፈርን ከመሸርሸር መከላከል እና ውሃን በአግባቡ መጠቀም የእያንዳንዱ ዜጋ ሀላፊነት ነው።
            """.trimIndent(),
        ),
        Textbook(
            id = "builtin_civics_7",
            title = "የዜግነት ትምህርት — 7ኛ ክፍል",
            subject = "ዜግነት",
            educationLevel = "primary",
            grade = 7,
            description = "መብቶች እና ግዴታዎች፣ ታማኝነት፣ ሰላም እና የጋራ መከባበር።",
            chapterCount = 3,
            fileSizeKb = 1760,
            accentColorHex = "#5A4E7C",
            uploadedBy = "tsehay_gibat_school",
            published = true,
            contentSummary = """
## ምዕራፍ 1፡ መልካም ሥነ-ምግባር
ታማኝነት፣ መከባበር፣ እውነት ተናጋሪነት እና ሌሎችን መርዳት በትምህርት ቤትም ሆነ በማህበረሰብ ውስጥ ወሳኝ ናቸው።

## ምዕራፍ 2፡ የልጆች መብት እና ሀላፊነት
ልጆች የመማር፣ የመጠበቅ እና ሀሳብን የመግለጽ መብት አላቸው። በተመሳሳይ ወላጆችን እና መምህራንን የማክበር እና የማጥናት ግዴታ አለባቸው።

## ምዕራፍ 3፡ የቡድን ስራ እና ሰላም
በመተባበር መስራት ችግሮችን በቀላሉ ለመፍታት እና ሰላማዊ የትምህርት አካባቢ ለመፍጠር ይረዳል።
            """.trimIndent(),
        ),
        Textbook(
            id = "builtin_primary_6",
            title = "አማርኛ እና ሒሳብ — 6ኛ ክፍል",
            subject = "ጠቅላላ",
            educationLevel = "primary",
            grade = 6,
            description = "ለስድስተኛ ክፍል ተማሪዎች መሰረታዊ የንባብ፣ የሰዋሰው እና የክፍልፋይ ሒሳብ ማጠቃለያ።",
            chapterCount = 3,
            fileSizeKb = 1950,
            accentColorHex = "#1B3E37",
            uploadedBy = "tsehay_gibat_school",
            published = true,
            contentSummary = """
## ምዕራፍ 1፡ ንባብ እና የቃላት ትርጉም
በየቀኑ 15 ደቂቃ ማንበብ የቃላት እውቀትን በከፍተኛ ደረጃ ያሳድጋል።

## ምዕራፍ 2፡ ክፍልፋዮች (Fractions)
1/2 + 1/4 = 2/4 + 1/4 = 3/4። ተመሳሳይ ታችኛው ቁጥር (Denominator) ማግኘት አስፈላጊ ነው።

## ምዕራፍ 3፡ የጤና አጠባበቅ
ንጹህ ውሃ መጠጣት፣ እጅን መታጠብ እና የተመጣጠነ ምግብ መመገብ ጤናማ ተማሪ ያደርጋል።
            """.trimIndent(),
        ),
        Textbook(
            id = "builtin_primary_8",
            title = "የ8ኛ ክፍል ብሔራዊ ፈተና ዝግጅት",
            subject = "ፈተና ዝግጅት",
            educationLevel = "primary",
            grade = 8,
            description = "ለስምንተኛ ክፍል ሚኒስትሪ ፈተና መዘጋጃ ቁልፍ ማጠቃለያዎች።",
            chapterCount = 3,
            fileSizeKb = 2800,
            accentColorHex = "#9E472A",
            uploadedBy = "tsehay_gibat_school",
            published = true,
            contentSummary = """
## ምዕራፍ 1፡ የጥናት ዘዴዎች
ፈተና ከመድረሱ በፊት የጊዜ ሰሌዳ አውጥቶ በየቀኑ ትንሽ ትንሽ ማጥናት ከመጨረሻ ቀን ጭንቀት ይከላከላል።

## ምዕራፍ 2፡ የሳይንስ ቁልፍ ቃላት
ፎቶሲንተሲስ፣ ግፊት፣ ኤሌክትሪክ እና የሰውነት አካላት ስርዓት በፈተና ብዙ ጊዜ ይመጣሉ።

## ምዕራፍ 3፡ የፈተና አመላለስ ስልት
ጥያቄውን በጥንቃቄ ሁለት ጊዜ አንብቡ፤ መጀመሪያ ቀላሎቹን ስሩ እና መልሳችሁን መልሳችሁ ፈትሹ።
            """.trimIndent(),
        ),
        Textbook(
            id = "builtin_secondary_9",
            title = "Mathematics & Physics — Grade 9",
            subject = "Mathematics",
            educationLevel = "secondary",
            grade = 9,
            description = "Foundational algebra, vectors, and motion for secondary school students.",
            chapterCount = 3,
            fileSizeKb = 3300,
            accentColorHex = "#1B3E37",
            uploadedBy = "tsehay_gibat_school",
            published = true,
            contentSummary = """
## Chapter 1: Real Numbers & Radicals
Understand rational vs irrational numbers and how to simplify square roots cleanly.

## Chapter 2: Kinematics & Motion
Speed = Distance / Time. Velocity includes direction, and acceleration is the rate of change of velocity.

## Chapter 3: Study Habits for High School
Practice deriving formulas instead of only memorizing them. Use the Ask AI tutor to test your understanding!
            """.trimIndent(),
        ),
    )

    val defaultAnnouncements: List<Announcement> = listOf(
        Announcement(
            id = "builtin_ann_welcome",
            title = "እንኳን ወደ ፀሐይ ግባት ትምህርት ቤት መተግበሪያ በደህና መጡ!",
            body = "ይህ መተግበሪያ የትምህርት ቤታችንን መጽሐፍት በነፃ አውርደው ኦፍላይን እንዲያነቡ፣ የጥናት ሰዓት ማንቂያ እንዲያዘጋጁ እና ከAI አስተማሪ እንዲጠይቁ ተዘጋጅቷል።",
            category = "admin",
            authorName = "የትምህርት ቤቱ አስተዳደር",
            authorId = "school_admin",
            published = true,
        ),
        Announcement(
            id = "builtin_ann_2fa",
            title = "የመለያዎን ደህንነት ለመጠበቅ 2FA ያብሩ",
            body = "ሁለት ደረጃ ማረጋገጫ (2FA) ካላበሩ እባክዎ ወደ ፕሮፋይል ገፅ ገብተው ደህንነትዎን ያጠናክሩ።",
            category = "security",
            authorName = "ደህንነት ክፍል",
            authorId = "school_admin",
            published = true,
        ),
        Announcement(
            id = "builtin_ann_feature",
            title = "አዲስ ፊውቸር፡ የድምፅ እና የፎቶ ስካን AI ጥያቄ!",
            body = "በ «ጠይቅ» ገፅ ላይ ጥያቄዎን በፅሁፍ፣ በፎቶ በማንሳት ወይም በድምፅ መጠየቅ ይችላሉ። AI-ዩ መልስ ከሰጠዎት በኋላ በራስዎ ምን እንደተረዱት ይጠይቅዎታል።",
            category = "feature",
            authorName = "ፀሐይ ግባት ቴክ",
            authorId = "school_admin",
            published = true,
        ),
    )
}
