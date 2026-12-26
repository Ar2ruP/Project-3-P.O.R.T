package ua.premierstudio.port

object InventoryData {
    val categories = listOf(
        "Всі",
        "Камери",
        "Дрони",
        "Радіосистеми",
        "Звук",
        "Ноутбуки",
        "Карти захоплення",
        "Контролери",
        "Кабелі"
    )

    fun getInitialInventory(): List<DemoEquipment> = listOf(
        // --- РАДІОСИСТЕМИ ---
        DemoEquipment("MIC-001", "Sony UWP-D", "Радіосистеми", "Приймач URX-P03 + Петлиця UTX-B03 + Ручний UTX-M03 • 470–638 MHz", "Вільний", StatusGreen),
        DemoEquipment("MIC-002", "Sennheiser EM 500", "Радіосистеми", "Бодіпак + Накамерний міні-приймач • (630–662 MHz)", "Вільний", StatusGreen),
        DemoEquipment("MIC-003", "Sennheiser EW 100 G3 (Петличний)", "Радіосистеми", "Приймач EM100 + Петлиця SK100 + Капсула XLR SKP100 • Range E (823–865 MHz)", "Вільний", StatusGreen),
        DemoEquipment("MIC-004", "Sennheiser EW 100 G3", "Радіосистеми", "Приймач EM100 + Ручний мікрофон SKM100 • Range E (823–865 MHz)", "Вільний", StatusGreen),
        DemoEquipment("MIC-005", "Sennheiser EW 100 G4", "Радіосистеми", "База EM100 G4 + Ручний SKM100 G4 • Range A (516–558 MHz)", "Вільний", StatusGreen, totalQty = 1, availableQty = 0),
        DemoEquipment("MIC-006", "Sennheiser EW 300 G3", "Радіосистеми", "База EM300 G3 + Ручний SKM 300 G3 • Range G (566–608 MHz)", "Вільний", StatusGreen, totalQty = 1, availableQty = 0),
        DemoEquipment("MIC-008", "JTS US-901D", "Радіосистеми", "База JTS US-901D + Мікрофон JTS DMC-3 • 782–806 MHz", "Вільний", StatusGreen),

        // --- КАМЕРИ ТА ОПТИКА ---
        DemoEquipment("CAM-001", "Apple iPhone 8", "Камери", "Mobile Phone • 2017 • 4K", "Вільна", StatusGreen),
        DemoEquipment("CAM-002", "Sony HDR-FX7", "Камери", "Camcorder • 2006 • HDV", "Вільна", StatusGreen),
        DemoEquipment("CAM-003", "Sony PMW-EX1", "Камери", "Camcorder • 2007 • Full HD XDCAM", "Вільна", StatusGreen),
        DemoEquipment("CAM-004", "Canon EOS 5D Mark II", "Камери", "DSLR • 2008 • Full HD • EF-mount", "Вільна", StatusGreen),
        DemoEquipment("CAM-005", "Canon EOS 5D Mark IV", "Камери", "DSLR • 2016 • 4K • EF-mount", "Вільна", StatusGreen),
        DemoEquipment("CAM-006", "Canon EOS R6", "Камери", "Бездзеркалка • 2020 • 4K • RF-mount", "Вільна", StatusGreen),
        DemoEquipment("CAM-007", "Canon EOS R6 Mark II", "Камери", "Бездзеркалка • 2022 • 4K • RF-mount", "Вільна", StatusGreen),
        DemoEquipment("CAM-008", "Canon CR-N100", "Камери", "PTZ-камера • 2023 • 4K • 20x Zoom", "Вільна", StatusGreen),
        DemoEquipment("CAM-009", "GoPro Hero 8", "Камери", "Action Camera • 2019 • 4K", "Вільна", StatusGreen),
        DemoEquipment("LENS-001", "Canon EF 24-70mm f/2.8L II USM", "Камери", "Об'єктив • EF", "Вільний", StatusGreen),
        DemoEquipment("LENS-002", "Canon EF 70-200mm f/2.8L IS II USM", "Камери", "Об'єктив • EF", "Вільний", StatusGreen),
        DemoEquipment("LENS-003", "Canon EF 35mm f/1.4L USM", "Камери", "Об'єктив • EF", "Вільний", StatusGreen),
        DemoEquipment("LENS-004", "Samyang 14mm T3.1 AS UMC", "Камери", "Об'єктив • EF", "Вільний", StatusGreen),
        DemoEquipment("LENS-005", "Canon RF 24-105mm f/4L IS USM", "Камери", "Об'єктив • RF", "Вільний", StatusGreen),
        DemoEquipment("LENS-006", "Canon EF 16-35mm f/2.8L II USM", "Камери", "Об'єктив • EF", "Вільний", StatusGreen),

        // --- ДРОНИ ---
        DemoEquipment("DRN-001", "DJI Phantom 4 Pro", "Дрони", "Дрон • 1\" CMOS • 4K 60fps • 20 MP", "Вільний", StatusGreen),
        DemoEquipment("DRN-002", "DJI Mini 4 Pro", "Дрони", "Дрон • 1/1.3\" CMOS • 4K 60fps HDR • До 249 г", "Вільний", StatusGreen),

        // --- КОНТРОЛЕРИ ---
        DemoEquipment("CTRL-001", "Elgato Stream Deck", "Контролери", "Пульт керування ефіром • vMix • Type-C", "Вільний", StatusGreen),
        DemoEquipment("CTRL-002", "Xbox Controller (Carbon Black)", "Контролери", "Геймпад • Bluetooth / USB-C", "Вільний", StatusGreen),
        DemoEquipment("CTRL-003", "Nintendo Wii Controller", "Контролери", "WiiUSoft • Bluetooth", "Доступно: 2 з 2", StatusGreen, totalQty = 2, availableQty = 2),

        // --- НОУТБУКИ ТА ПК ---
        DemoEquipment("LAP-001", "MSI GE62 7RE Apache Pro", "Ноутбуки", "i7-7700HQ • 32GB • GTX 1050Ti • 970 Evo Plus", "Вільний", StatusGreen),
        DemoEquipment("LAP-002", "MSI Titan GT77HX 13VI-028US", "Ноутбуки", "i9-13980HX • 128GB DDR5 • RTX 4090", "Вільний", StatusGreen),
        DemoEquipment("LAP-003", "MacBook Pro 15\" 2017", "Ноутбуки", "i7-7700HQ • 16GB • Radeon Pro 555 • 512GB", "Вільний", StatusGreen),
        DemoEquipment("LAP-004", "MacBook Pro 16\" 2019", "Ноутбуки", "i7-9750H • 16GB • Radeon Pro 5300M", "Вільний", StatusGreen),
        DemoEquipment("LAP-005", "MacBook Pro 13\" 2020", "Ноутбуки", "Apple M1 • 16GB LPDDR4X • 512GB SSD", "Вільний", StatusGreen),
        DemoEquipment("PC-001", "GHOST PC", "Ноутбуки", "ПК • i7-3770K • 32GB • GTX 1070Ti • 1TB SSD", "Вільний", StatusGreen),
        DemoEquipment("PC-002", "AORUS", "Ноутбуки", "ПК • i7-8700 • 64GB • RTX 2080Ti", "Вільний", StatusGreen),
        DemoEquipment("PC-003", "TUF", "Ноутбуки", "ПК • Ryzen 9 5950X • 128GB • RX 6950XT • 1TB", "Вільний", StatusGreen),
        DemoEquipment("PC-004", "OLD", "Ноутбуки", "ПК • Core 2 Duo E8600 • 8GB • RX650 • 60GB", "Вільний", StatusGreen),

        // --- ЗВУК ---
        DemoEquipment("AUD-001", "Zoom LiveTrak L-8", "Звук", "Мікшер / рекордер • 8 каналів • USB інтерфейс", "Вільний", StatusGreen),
        DemoEquipment("AUD-002", "Zoom H4n", "Звук", "Портативний рекордер • 4 канали • 2x XLR", "Вільний", StatusGreen),
        DemoEquipment("AUD-003", "Zoom H6essential", "Звук", "Портативний рекордер • 6 каналів • 32-bit Float", "Вільний", StatusGreen),

        // --- КАРТИ ЗАХОПЛЕННЯ ТА ВІДЕОМІКШЕРИ ---
        DemoEquipment("CAP-001", "Blackmagic ATEM Mini Pro", "Карти захоплення", "Відеомікшер • 4x HDMI In • HDMI Out • USB-C / LAN", "Вільний", StatusGreen),
        DemoEquipment("CAP-002", "Hagibis USB 3.0 (x3)", "Карти захоплення", "Карти захоплення • HDMI → USB 3.0", "Доступно: 3 з 3", StatusGreen, totalQty = 3, availableQty = 3),
        DemoEquipment("CAP-003", "Unisheen SDI + HDMI", "Карти захоплення", "SDI + HDMI In • HDMI Loop Out • USB 3.0", "Вільна", StatusGreen),
        DemoEquipment("CAP-004", "Hagibis 4K", "Карти захоплення", "Карта захоплення 4K • HDMI → USB", "Вільна", StatusGreen),
        DemoEquipment("CAP-005", "USB Capture Dongle (Свисток)", "Карти захоплення", "Бюджетна карта захоплення • HDMI → USB", "Вільна", StatusGreen),
        DemoEquipment("CAP-006", "Blue HDMI Capture (з HDMI Out)", "Карти захоплення", "Блакитна карта • HDMI In + Loop Out • USB", "Вільна", StatusGreen),

        // --- КАБЕЛІ ТА МЕРЕЖЕВІ ПОДОВЖУВАЧІ ---
        DemoEquipment("CBL-HDMI10", "Кабель HDMI 10m", "Кабелі", "HDMI ↔ HDMI • 10 м", "Доступно: 4 з 5", StatusGreen, "⚠️ 1 надламаний (у ремонті)", totalQty = 5, availableQty = 4),
        DemoEquipment("PWR-001", "Переноска 12м", "Кабелі", "Мережевий подовжувач 220V • 12 м", "Вільна", StatusGreen),
        DemoEquipment("PWR-002", "Переноска 10м (x3)", "Кабелі", "Мережеві подовжувачі 220V • 10 м", "Доступно: 3 з 3", StatusGreen, totalQty = 3, availableQty = 3),
        DemoEquipment("PWR-003", "Переноска 7м", "Кабелі", "Мережевий подовжувач 220V • 7 м", "Вільна", StatusGreen),
        DemoEquipment("PWR-004", "Переноска 5м (x4)", "Кабелі", "Мережеві подовжувачі 220V • 5 м", "Доступно: 3 з 4", StatusGreen, "⚠️ 1 шт. потребує ремонту", totalQty = 4, availableQty = 3),
        DemoEquipment("PWR-005", "Переноска 3м (x4)", "Кабелі", "Мережеві подовжувачі 220V • 3 м", "Доступно: 3 з 4", StatusGreen, "⚠️ 1 шт. потребує ремонту", totalQty = 4, availableQty = 3),
        DemoEquipment("PWR-006", "Переноска 2м", "Кабелі", "Мережевий подовжувач 220V • 2 м", "Вільна", StatusGreen)
    )

    fun getInitialEvents(): List<StudioEvent> = listOf(
        StudioEvent(
            id = 1,
            title = "Тестовий ефір Premier-Studio",
            dateTime = "20.11.2026 • 14:00 – 18:00",
            location = "Івано-Франківськ, Студія",
            price = "8 500 грн",
            equipmentQuantities = emptyMap(),
            equipmentNames = listOf(
                "CAM-007 • Canon EOS R6 Mark II",
                "CAP-001 • Blackmagic ATEM Mini Pro",
                "MIC-003 • Sennheiser EW 100 G3"
            ),
            isCompleted = true
        )
    )
}