package com.balaadithya123.app1.data.seed

import com.balaadithya123.app1.data.model.*
import java.time.LocalDate

object SeedDirectory {
    val popularLocalities = listOf(
        "Chennai",
        "Indiranagar, Bangalore",
        "Koramangala, Bangalore",
        "HSR Layout, Bangalore",
        "Whitefield, Bangalore",
        "Jayanagar, Bangalore",
        "Coimbatore"
    )

    val workers = listOf(
        Worker(
            id = "w1",
            name = "Ramesh Kumar",
            category = "Electrician",
            locality = "Adyar, Chennai",
            experienceYears = 8,
            rating = 4.8,
            reviewsCount = 120,
            verified = true,
            availableToday = true,
            urgentToday = true,
            phone = "9845012345",
            dailyRate = 800,
            about = "Certified residential and commercial electrician with 8+ years in wiring, MCB panels, inverter setup, smart switches, and fault diagnostics.",
            services = listOf("Wiring & Rewiring", "MCB & Fuse Box", "Inverter Backup", "Fan & Light Fitting"),
            portfolioLabels = listOf("3-Phase Distribution Panel", "Concealed Living Room Lighting", "Inverter UPS Wiring"),
            agencyName = "Metro Electricals Chennai",
            distanceKm = 1.2,
            replyMinutes = 8,
            whatsappClicks7d = 24,
            confirmedJobs = 34
        ),
        Worker(
            id = "w2",
            name = "Suresh Murthy",
            category = "Plumber",
            locality = "T. Nagar, Chennai",
            experienceYears = 10,
            rating = 4.9,
            reviewsCount = 67,
            verified = true,
            availableToday = true,
            urgentToday = false,
            phone = "9845023456",
            dailyRate = 900,
            about = "Specialized in concealed pipe leak detection, bathroom fittings, geyser installation, pressure pump servicing, and overhead tank cleaning.",
            services = listOf("Leak Detection", "Tap & Mixer Setup", "Geyser Fitting", "Water Motor Repair"),
            portfolioLabels = listOf("Jaquar Bathroom Fitting", "Terrace Booster Pump Line", "Kitchen Sink Traps"),
            distanceKm = 2.1,
            replyMinutes = 10,
            whatsappClicks7d = 19,
            confirmedJobs = 28
        ),
        Worker(
            id = "w3",
            name = "Anand Sharma",
            category = "Carpenter",
            locality = "Velachery, Chennai",
            experienceYears = 12,
            rating = 4.7,
            reviewsCount = 48,
            verified = true,
            availableToday = false,
            urgentToday = false,
            phone = "9845034567",
            dailyRate = 1050,
            about = "Master craftsman for custom teak doors, modular kitchen alignment, hydraulic beds, sliding wardrobes, and lock replacement.",
            services = listOf("Custom Wardrobe", "Modular Kitchen", "Door Alignment", "Furniture Assembly"),
            portfolioLabels = listOf("Sliding Laminate Wardrobe", "Teak Main Door Frame", "Modular Loft Shutter"),
            agencyName = "Southern Woodcraft Co",
            distanceKm = 3.4,
            replyMinutes = 15,
            whatsappClicks7d = 12,
            confirmedJobs = 22
        ),
        Worker(
            id = "w4",
            name = "Manoj Reddy",
            category = "Painting",
            locality = "Indiranagar, Bangalore",
            experienceYears = 7,
            rating = 4.6,
            reviewsCount = 39,
            verified = true,
            availableToday = true,
            urgentToday = true,
            phone = "9845045678",
            dailyRate = 750,
            about = "Dust-free interior wall painting, exterior weather-coat, terrace waterproofing, texture accent walls, and wood polishing.",
            services = listOf("Interior Painting", "Waterproofing", "Texture Walls", "Wood Polishing"),
            portfolioLabels = listOf("Royal Matte Living Room", "Terrace Dr. Fixit Coat", "Walnut Wood Polish"),
            distanceKm = 1.9,
            replyMinutes = 12,
            whatsappClicks7d = 16,
            confirmedJobs = 19
        ),
        Worker(
            id = "w5",
            name = "Lakshmi Home Care",
            category = "Cleaning",
            locality = "Anna Nagar, Chennai",
            experienceYears = 6,
            rating = 4.9,
            reviewsCount = 94,
            verified = true,
            availableToday = true,
            urgentToday = true,
            phone = "9845056789",
            dailyRate = 650,
            about = "Complete 2BHK/3BHK deep home cleaning, chimney & kitchen degreasing, sofa foam shampooing, and move-in sanitization.",
            services = listOf("Full Home Deep Clean", "Kitchen Degreasing", "Sofa Shampooing", "Bathroom Descaling"),
            portfolioLabels = listOf("3BHK Move-in Clean", "Chimney Hood Degrease", "Marble Floor Buffing"),
            distanceKm = 1.5,
            replyMinutes = 6,
            whatsappClicks7d = 31,
            confirmedJobs = 45
        ),
        Worker(
            id = "w6",
            name = "Karthik AC & Cooling",
            category = "AC Repair",
            locality = "Koramangala, Bangalore",
            experienceYears = 9,
            rating = 4.8,
            reviewsCount = 55,
            verified = true,
            availableToday = true,
            urgentToday = true,
            phone = "9845067890",
            dailyRate = 950,
            about = "Split & inverter AC jet-pump servicing, R32/R410 refrigerant charging, PCB troubleshooting, and copper piping.",
            services = listOf("Jet AC Servicing", "Gas Top-up", "Split Uninstallation", "PCB Diagnostics"),
            portfolioLabels = listOf("Foam Jet Coil Wash", "Outdoor Condenser Mount", "Copper Line Brazing"),
            distanceKm = 2.8,
            replyMinutes = 9,
            whatsappClicks7d = 21,
            confirmedJobs = 31
        ),
        Worker(
            id = "w7",
            name = "Vikram Masonry Works",
            category = "Mason",
            locality = "HSR Layout, Bangalore",
            experienceYears = 14,
            rating = 4.7,
            reviewsCount = 33,
            verified = true,
            availableToday = true,
            urgentToday = false,
            phone = "9845078901",
            dailyRate = 1100,
            about = "Tile laying, bathroom waterproofing grouting, plastering, brick partition walls, and granite countertop fixing.",
            services = listOf("Tile Fixing", "Plaster & Patchwork", "Waterproof Grout", "Granite Platform"),
            portfolioLabels = listOf("Vitrified Tile Floor", "Bathroom Epoxy Grouting"),
            distanceKm = 4.2,
            replyMinutes = 18,
            whatsappClicks7d = 9,
            confirmedJobs = 16
        ),
        Worker(
            id = "w8",
            name = "Arjun Appliance Tech",
            category = "Appliance Repair",
            locality = "Mylapore, Chennai",
            experienceYears = 5,
            rating = 4.4,
            reviewsCount = 19,
            verified = false,
            availableToday = true,
            urgentToday = false,
            phone = "9845089012",
            dailyRate = 700,
            about = "Front-load washing machine drum bearing replacement, microwave magnetron repair, and refrigerator thermostat calibration.",
            services = listOf("Washing Machine", "Refrigerator Cooling", "Microwave Oven", "RO Pump"),
            portfolioLabels = listOf("LG Front Load Drum"),
            distanceKm = 2.0,
            replyMinutes = 20,
            whatsappClicks7d = 6,
            confirmedJobs = 9
        )
    )

    val agencies = listOf(
        Agency(
            id = "ag1",
            name = "Metro Electricals Chennai",
            contactPersonName = "Prakash Raj",
            phone = "9840112233",
            email = "team@metroelectricals.in",
            location = "Adyar, Chennai",
            categories = listOf("Electrician", "AC Repair"),
            serviceLocations = listOf("Adyar, Chennai", "Mylapore, Chennai", "T. Nagar, Chennai"),
            teamSizeBand = "6-15",
            verified = true,
            description = "Licensed electrical and HVAC contracting team serving apartments, offices, and villas across Chennai.",
            agencyCode = "AGN-7K2P",
            rating = 4.9,
            linkedWorkerIds = listOf("w1", "w6")
        ),
        Agency(
            id = "ag2",
            name = "Southern Woodcraft Co",
            contactPersonName = "Deepak Nair",
            phone = "9840998877",
            email = "hello@southernwoodcraft.in",
            location = "Velachery, Chennai",
            categories = listOf("Carpenter", "Painting"),
            serviceLocations = listOf("Velachery, Chennai", "Indiranagar, Bangalore"),
            teamSizeBand = "2-5",
            verified = true,
            description = "End-to-end interior woodwork, renovation, and dust-free painting crew with transparent daily rates.",
            agencyCode = "AGN-4M9X",
            rating = 4.7,
            linkedWorkerIds = listOf("w3", "w4")
        )
    )

    val suppliers = listOf(
        Supplier(
            id = "s1",
            name = "Sri Venkateshwara Sand & Aggregates",
            category = "Sand",
            description = "M-Sand, P-Sand, 20mm blue metal jelly & river sand delivered in 1-unit and 3-unit tipper loads.",
            area = "Guindy",
            city = "Chennai",
            deliveryRadiusKm = 25,
            servicePincodes = listOf("600032", "600020", "600042"),
            contactName = "Murugan",
            phone = "9845111111",
            rating = 4.8,
            products = listOf(
                SupplierProduct("p1", "Double-Washed M-Sand", "cubic ft", 58, LocalDate.now().minusDays(2).toString()),
                SupplierProduct("p2", "Plastering P-Sand", "cubic ft", 66, LocalDate.now().minusDays(2).toString()),
                SupplierProduct("p3", "20mm Blue Metal Aggregate", "cubic ft", 48, LocalDate.now().minusDays(18).toString())
            )
        ),
        Supplier(
            id = "s2",
            name = "UltraTech & Dalmia Depot",
            category = "Cement",
            description = "Fresh factory-batch OPC 53, PPC, and white putty bags with same-day unloading.",
            area = "Adyar",
            city = "Chennai",
            deliveryRadiusKm = 18,
            servicePincodes = listOf("600020", "600017", "600028"),
            contactName = "Senthil",
            phone = "9845222222",
            rating = 4.9,
            products = listOf(
                SupplierProduct("p4", "UltraTech PPC Cement 50kg", "bag", 395, LocalDate.now().minusDays(1).toString()),
                SupplierProduct("p5", "Dalmia DSP OPC 53 50kg", "bag", 420, LocalDate.now().minusDays(3).toString())
            )
        ),
        Supplier(
            id = "s3",
            name = "Apex Red Bricks & AAC Blocks",
            category = "Bricks & Blocks",
            description = "Chamber-burnt wire-cut red bricks, fly-ash bricks, and lightweight 4-inch/6-inch AAC blocks.",
            area = "HSR Layout",
            city = "Bangalore",
            deliveryRadiusKm = 30,
            servicePincodes = listOf("560102", "560034", "560076"),
            contactName = "Raju",
            phone = "9845333333",
            rating = 4.7,
            products = listOf(
                SupplierProduct("p6", "Chamber Wire-Cut Red Brick", "piece", 11, LocalDate.now().minusDays(5).toString()),
                SupplierProduct("p7", "600x200x150mm AAC Block", "block", 54, LocalDate.now().minusDays(20).toString())
            )
        ),
        Supplier(
            id = "s4",
            name = "Tiscon TMT & Scaffolding Rentals",
            category = "Steel",
            description = "Fe550D TMT reinforcement bars 8mm–16mm and heavy-duty scaffolding pipe rentals.",
            area = "Whitefield",
            city = "Bangalore",
            deliveryRadiusKm = 35,
            servicePincodes = listOf("560066", "560037", "560048"),
            contactName = "Harish",
            phone = "9845444444",
            rating = 4.9,
            products = listOf(
                SupplierProduct("p8", "Tata Tiscon 12mm Fe550D", "kg", 72, LocalDate.now().toString()),
                SupplierProduct("p9", "Binding Wire Roll", "kg", 88, LocalDate.now().minusDays(4).toString())
            )
        )
    )

    val defaultReminders = listOf(
        HomeReminder("r1", "ac_servicing", "AC servicing", 4, LocalDate.now().minusMonths(4).plusDays(3).toString(), "AC Repair"),
        HomeReminder("r2", "ro_filter", "RO/water purifier filter", 6, LocalDate.now().minusMonths(6).minusDays(5).toString(), "Plumber"),
        HomeReminder("r3", "inverter_battery_check", "Inverter battery check", 3, LocalDate.now().minusMonths(1).toString(), "Electrician"),
        HomeReminder("r4", "chimney_exhaust_clean", "Chimney/exhaust deep clean", 6, LocalDate.now().minusMonths(3).toString(), "Cleaning")
    )

    val defaultRates = listOf(
        WorkerRate("wr1", "w1", "Electrician", "Chennai", "Ceiling fan / light installation", 350, 500, RateUnit.JOB),
        WorkerRate("wr2", "w1", "Electrician", "Chennai", "Full day wiring / troubleshooting", 750, 950, RateUnit.DAY),
        WorkerRate("wr3", "w1", "Electrician", "Chennai", "MCB board replacement", 850, 1300, RateUnit.JOB),
        WorkerRate("wr4", "w2", "Plumber", "Chennai", "Tap / mixer valve replacement", 300, 450, RateUnit.JOB),
        WorkerRate("wr5", "w2", "Plumber", "Chennai", "Full day plumbing service", 800, 1000, RateUnit.DAY),
        WorkerRate("wr6", "w2", "Plumber", "Bangalore", "Geyser mounting & inlet piping", 650, 900, RateUnit.JOB),
        WorkerRate("wr7", "w3", "Carpenter", "Chennai", "Full day carpentry work", 950, 1250, RateUnit.DAY),
        WorkerRate("wr8", "w3", "Carpenter", "Chennai", "Door lock & hinge alignment", 400, 650, RateUnit.JOB),
        WorkerRate("wr9", "w4", "Painting", "Bangalore", "Per day skilled painter", 700, 900, RateUnit.DAY),
        WorkerRate("wr10", "w5", "Cleaning", "Chennai", "2BHK deep cleaning visit", 1800, 2600, RateUnit.JOB),
        WorkerRate("wr11", "w6", "AC Repair", "Chennai", "Split AC jet servicing", 500, 700, RateUnit.JOB),
        WorkerRate("wr12", "w6", "AC Repair", "Bangalore", "Split AC jet servicing", 550, 750, RateUnit.JOB)
    )

    val defaultJobSlips = listOf(
        JobSlip("js1", "w1", "Ramesh Kumar", "Electrician", "MCB tripping fix & hall wiring", "Replaced 32A RCBO and balanced living room phase load.", 950, RateUnit.JOB, 0, LocalDate.now().minusDays(2).toString(), "Adyar, Chennai", JobStatus.CONFIRMED, "SLIP-91A2"),
        JobSlip("js2", "w1", "Ramesh Kumar", "Electrician", "Inverter battery cabling", "Installed heavy-gauge copper lugs.", 800, RateUnit.DAY, 200, LocalDate.now().minusDays(8).toString(), "Chennai", JobStatus.CONFIRMED, "SLIP-73B9"),
        JobSlip("js3", "w1", "Ramesh Kumar", "Electrician", "3-Phase stabilizer setup", "Main line voltage guard installation.", 1200, RateUnit.JOB, 0, LocalDate.now().minusDays(14).toString(), "Chennai", JobStatus.CONFIRMED, "SLIP-42C1"),
        JobSlip("js4", "w1", "Ramesh Kumar", "Electrician", "Ceiling fan capacitor change", "Replaced two 2.5uF capacitors.", 450, RateUnit.JOB, 0, LocalDate.now().minusDays(21).toString(), "Chennai", JobStatus.CONFIRMED, "SLIP-19D4"),
        JobSlip("js5", "w1", "Ramesh Kumar", "Electrician", "Kitchen socket earthing", "Tested earth continuity and installed 16A socket.", 600, RateUnit.JOB, 0, LocalDate.now().minusDays(27).toString(), "Chennai", JobStatus.CONFIRMED, "SLIP-88E0"),
        JobSlip("js6", "w2", "Suresh Murthy", "Plumber", "Bathroom diverter cartridge swap", "Pending customer confirmation.", 750, RateUnit.JOB, 0, LocalDate.now().toString(), "T. Nagar, Chennai", JobStatus.PENDING, "SLIP-55K7")
    )

    val defaultCallbacks = listOf(
        CallbackRequest("cb1", "w1", "Ramesh Kumar", "Karthikeyan S", "9841055443", "MCB keeps tripping in kitchen", "Today 4–6 PM", "3-phase meter box near gate", "new"),
        CallbackRequest("cb2", "w2", "Suresh Murthy", "Divya Menon", "9841077665", "Overhead tank float valve leak", "Tomorrow morning", "Ask for terrace key at security", "contacted")
    )

    val defaultProjects = listOf(
        AgencyProject("pr1", "Villa Full Rewiring & Earthing", "Aravind Krishnan", "Ramesh Kumar", "Electrician", "Adyar, Chennai", "2026-11-22", "in_progress"),
        AgencyProject("pr2", "2BHK Modular Wardrobe Polish", "Meenakshi R", "Anand Sharma", "Carpenter", "Velachery, Chennai", "2026-11-28", "active")
    )
}
