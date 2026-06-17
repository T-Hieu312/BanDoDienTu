package com.example.bandodientu.database;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.example.bandodientu.model.Category;
import com.example.bandodientu.model.Notification;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.model.User;
import com.example.bandodientu.model.Wishlist;
import java.util.ArrayList;
import java.util.List;

@Database(entities = {User.class, Category.class, Product.class, Order.class, OrderDetail.class, Wishlist.class, Notification.class}, version = 10, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;
    public abstract ShopDao shopDao();

    static final Migration MIGRATION_8_9 = new Migration(8, 9) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `Notifications` (" +
                "`notification_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`user_id` INTEGER NOT NULL, " +
                "`type` TEXT, " +
                "`extra_data` TEXT, " +
                "`timestamp` TEXT, " +
                "`is_read` INTEGER NOT NULL DEFAULT 0)");
        }
    };

    static final Migration MIGRATION_9_10 = new Migration(9, 10) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE Products ADD COLUMN `stock` INTEGER NOT NULL DEFAULT 100");
        }
    };

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "electronic_shop_db")
                    .fallbackToDestructiveMigration()
                    .addMigrations(MIGRATION_8_9, MIGRATION_9_10)
                    .build();
            instance.seedData();
        }
        return instance;
    }

    private static Product mkProd(int cat, String nameVi, String nameEn, int price, String img, String desc, String descEn) {
        Product p = new Product(cat, nameVi, price, img, desc);
        p.setNameEn(nameEn);
        p.setDescriptionEn(descEn);
        return p;
    }

    private void seedData() {
        if (shopDao().getAllCategories().isEmpty()) {
            List<Category> categories = new ArrayList<>();

            Category c1 = new Category();
            c1.name = "Điện lạnh";
            c1.image = "dienlanh";

            Category c2 = new Category();
            c2.name = "Điện tử";
            c2.image = "dientu";

            Category c3 = new Category();
            c3.name = "Điện gia dụng";
            c3.image = "giadung";

            Category c4 = new Category();
            c4.name = "Điện thoại";
            c4.image = "dienthoai";

            Category c5 = new Category();
            c5.name = "Sản phẩm khác";
            c5.image = "khac";

            categories.add(c1); categories.add(c2); categories.add(c3);
            categories.add(c4); categories.add(c5);
            shopDao().insertCategories(categories);

            User admin = new User();
            admin.full_name = "Admin Manager";
            admin.email = "admin@gmail.com";
            admin.password = "admin123";
            admin.role = 1;
            shopDao().insertUser(admin);

            List<Product> products = new ArrayList<>();

            // ===== Điện lạnh (cat 1) =====
            products.add(mkProd(1,
                "Tủ Lạnh Panasonic Inverter 540 Lít NR-YW590YHHV",
                "Panasonic Inverter Refrigerator 540L NR-YW590YHHV",
                30999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_28210/tu-lanh-panasonic-inverter-540-lit-nryw590yhhv-main--553.png",
                "Nếu bạn đang tìm kiếm một chiếc tủ lạnh cao cấp, dung tích lớn, thì tủ lạnh Panasonic Inverter 540 Lít NR-YW590YHHV là một lựa chọn hợp lý.",
                "A premium large-capacity refrigerator with Inverter technology for superior energy efficiency and optimal food preservation."));
            products.add(mkProd(1,
                "Tủ Lạnh Panasonic Inverter 495 Lít PRIME+ Edition NR-CW530HVK9",
                "Panasonic Inverter Refrigerator 495L PRIME+ Edition NR-CW530HVK9",
                60999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36841/tu-lanh-panasonic-inverter-495-lit-prime-edition-nrcw530hvk9-main--225.png",
                "Tủ Lạnh Panasonic Inverter 495 Lít PRIME+ Edition NR-CW530HVK9 là sự kết hợp hoàn hảo giữa thiết kế hiện đại và công nghệ bảo quản thực phẩm tiên tiến.",
                "A top-tier PRIME+ refrigerator combining elegant modern design with Panasonic's most advanced food preservation technology."));
            products.add(mkProd(1,
                "Tủ Lạnh LG Inverter 635 Lít GR-G257SV",
                "LG Inverter Refrigerator 635L GR-G257SV",
                50999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33969/tu-lanh-lg-inverter-635-lit-grg257sv-main--19.png",
                "Tủ Lạnh LG Inverter 635 Lít GR-G257SV không chỉ là một thiết bị tiện ích mà còn là điểm nhấn sang trọng trong không gian bếp.",
                "A spacious 635-litre LG Inverter refrigerator that doubles as a luxury statement piece for your kitchen space."));
            products.add(mkProd(1,
                "Máy Giặt Panasonic Inverter 10.5 Kg NA-V105FC1LV",
                "Panasonic Inverter Washing Machine 10.5kg NA-V105FC1LV",
                8999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36616/may-giat-panasonic-inverter-105-kg-nav105fc1lv-main-327810.webp",
                "Máy Giặt Panasonic Inverter 10.5 Kg NA-V105FC1LV sở hữu thiết kế lồng ngang hiện đại, tích hợp nhiều chương trình giặt tiện lợi.",
                "A modern front-load Inverter washer with versatile washing programs and a sleek design suited for today's homes."));
            products.add(mkProd(1,
                "Máy Giặt Toshiba Inverter 10.5 Kg TW-BL115A2V(SS)",
                "Toshiba Inverter Washing Machine 10.5kg TW-BL115A2V(SS)",
                6999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_29430/may-giat-toshiba-inverter-105-kg-twbl115a2vss-main--323.png",
                "Máy giặt Toshiba Inverter 10.5 Kg TW-BL115A2V(SS) sở hữu thiết kế hiện đại, được trang bị công nghệ giặt Greatwaves tạo sóng nước mạnh mẽ giúp đánh bay mọi vết bẩn cứng đầu.",
                "A modern Toshiba Inverter washer featuring Greatwaves technology that generates powerful water currents to remove the toughest stains."));
            products.add(mkProd(1,
                "Máy Giặt Simplehome Inverter 12 Kg TWF120",
                "Simplehome Inverter Washing Machine 12kg TWF120",
                7899999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_38451/may-giat-simplehome-inverter-12-kg-twf120-main-329645.webp",
                "Máy Giặt Simplehome Inverter 12 Kg TWF120 giúp xử lý lượng đồ \"khủng\" mỗi ngày mà vẫn tối ưu chi phí điện năng hiệu quả cho các gia đình đông thành viên.",
                "A large 12kg Inverter washer designed for big families, handling heavy laundry loads while keeping energy costs low."));
            products.add(mkProd(1,
                "Tủ Đông Sanaky 100 Lít VH-150HY2",
                "Sanaky Freezer 100L VH-150HY2",
                5999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_25217/tu-dong-sanaky-100-lit-vh150hy2-main-25217.png",
                "Tủ Đông Sanaky 100 Lít VH-150HY2 là dòng tủ đông cỡ nhỏ được đông đảo người dùng yêu thích nhờ thiết kế hiện đại, công nghệ làm lạnh 360 độ.",
                "A popular compact chest freezer with a modern design and 360-degree cooling technology for even temperature distribution."));
            products.add(mkProd(1,
                "Tủ Đông Mát Darling 230 Lít DMF-2688W2",
                "Darling Frost-Free Freezer 230L DMF-2688W2",
                4699999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_32906/tu-dong-mat-darling-230-lit-dmf2688w2-main-32906.png",
                "Tủ Đông Mát Darling 230 Lít DMF-2688W2 có 1 ngăn đông và 1 ngăn mát cho phép người dùng tối ưu việc lưu trữ thực phẩm.",
                "A dual-compartment frost-free unit with separate freezing and cooling zones, perfect for flexible food storage."));
            products.add(mkProd(1,
                "Tủ Đông Mát Sanaky 220 Lít VH-2899W2KD",
                "Sanaky Frost-Free Freezer 220L VH-2899W2KD",
                63999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33202/tu-dong-mat-sanaky-220-lit-vh2899w2kd-main-33202.png",
                "Tủ Đông Mát Sanaky 220 Lít VH-2899W2KD mang đến hiệu suất làm lạnh vượt trội với công nghệ hiện đại, giúp giữ thực phẩm luôn tươi ngon.",
                "A high-performance 220L frost-free chest freezer with advanced cooling technology to keep your food fresh and well-preserved."));
            products.add(mkProd(1,
                "Máy Lạnh Panasonic Inverter 1 Hp CU/CS-PU9CKH-8D",
                "Panasonic Inverter Air Conditioner 1HP CU/CS-PU9CKH-8D",
                16999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_37736/may-lanh-panasonic-inverter-1-hp-cucspu9ckh8d-main--50.png",
                "Máy Lạnh Panasonic Inverter 1 Hp CU/CS-PU9CKH-8D là giải pháp làm mát tối ưu, kết hợp hài hòa giữa hiệu năng mạnh mẽ và khả năng tiết kiệm điện vượt trội.",
                "An optimal 1HP Inverter air conditioner offering powerful cooling performance with outstanding energy-saving capability."));
            products.add(mkProd(1,
                "Máy Lạnh Samsung Inverter 1 Hp AR10DYHZAWKNSV",
                "Samsung Inverter Air Conditioner 1HP AR10DYHZAWKNSV",
                8999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34168/may-lanh-samsung-inverter-1-hp-ar10dyhzawknsv-main-34168.png",
                "Máy Lạnh Samsung Inverter 1 Hp AR10DYHZAWKNSV có khả năng làm lạnh nhanh cho toàn căn phòng nhờ trang bị công nghệ Fast Cooling.",
                "A 1HP Samsung Inverter air conditioner equipped with Fast Cooling technology for rapid whole-room temperature control."));
            products.add(mkProd(1,
                "Máy Lạnh Daikin Inverter 1 Hp FTKM25AVMV",
                "Daikin Inverter Air Conditioner 1HP FTKM25AVMV",
                12999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_37743/may-lanh-daikin-inverter-1-hp-ftkm25avmv-main-328937.webp",
                "Máy Lạnh Daikin Inverter 1 Hp FTKM25AVMV nổi bật với công nghệ Inverter giúp tiết kiệm điện và vận hành êm ái, kết hợp luồng gió 3D phân bổ hơi lạnh đồng đều.",
                "A 1HP Daikin Inverter air conditioner with whisper-quiet operation and 3D airflow for uniform cooling throughout the room."));

            // ===== Điện tử (cat 2) =====
            products.add(mkProd(2,
                "Sony BRAVIA 3 LED 4K 55 Inch K-55S30",
                "Sony BRAVIA 3 LED 4K 55-inch TV K-55S30",
                17990000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34471/sony-bravia-3-led-4k-55-inch-k55s30-main--407_450.png.webp",
                "Google Tivi Sony 4K 55 Inch K-55S30 hiện đại với hình ảnh sắc nét và âm thanh sống động.",
                "A 55-inch 4K Google TV with vivid picture quality and immersive sound for a premium home entertainment experience."));
            products.add(mkProd(2,
                "Smart Tivi LG OLED AI 4K 55 Inch OLED55B6PSA",
                "LG OLED AI 4K Smart TV 55-inch OLED55B6PSA",
                27990000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_38032/smart-tivi-lg-oled-ai-4k-55-inch-oled55b6psa-main--759_450.png.webp",
                "TV LG thông minh tích hợp nhiều tính năng nổi bật với công nghệ OLED và trí tuệ nhân tạo.",
                "A 55-inch 4K OLED Smart TV with AI-enhanced picture and sound processing for a truly premium viewing experience."));
            products.add(mkProd(2,
                "Sony BRAVIA 8 OLED 4K 55 Inch K-55XR80",
                "Sony BRAVIA 8 OLED 4K 55-inch TV K-55XR80",
                38990000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34685/sony-bravia-8-oled-4k-55-inch-k55xr80-main--607_450.png.webp",
                "Google Tivi OLED Sony 4K 55 Inch K-55XR80 sở hữu vẻ đẹp hài hòa với công nghệ hình ảnh đỉnh cao.",
                "Sony's flagship 55-inch 4K OLED TV combining breathtaking design with the brand's most advanced picture processing technology."));
            products.add(mkProd(2,
                "Loa Kéo Nanomax K-1200",
                "Nanomax K-1200 Speaker System",
                5790000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34114/loa-keo-nanomax-k1200-main-34114_450.png.webp",
                "Loa kéo Nanomax K-1200 với âm thanh mạnh mẽ, bass sâu phù hợp cho giải trí gia đình và hội nghị.",
                "The Nanomax K-1200 delivers powerful sound with deep bass, ideal for home entertainment and events."));
            products.add(mkProd(2,
                "Loa Kéo Nanomax K-18X5",
                "Nanomax K-18X5 Speaker System",
                9696000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_32621/loa-keo-nanomax-k18x5-main-32621_450.png.webp",
                "Loa kéo Nanomax K-18X5 là dòng loa chất lượng đến từ thương hiệu Nanomax uy tín trên thị trường điện tử Việt Nam.",
                "A premium Nanomax portable speaker delivering concert-quality sound for karaoke and home entertainment."));
            products.add(mkProd(2,
                "Loa Thùng Boston Audio BA-500V",
                "Boston Audio BA-500V Cabinet Speaker",
                8799000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36863/loa-thung-bosto_main_800_1020.png.webp",
                "Một chiếc loa tốt không chỉ tái tạo âm nhạc một cách trung thực mà còn phải mang lại cảm xúc trọn vẹn.",
                "A high-fidelity cabinet speaker that faithfully reproduces music with depth and emotion for the true audiophile."));
            products.add(mkProd(2,
                "Loa Nghe Nhạc và Karaoke Hi-Fi PARAMAX EURO 8 Limited (Walnut)",
                "Paramax EURO 8 Limited Walnut Hi-Fi Karaoke Speaker",
                13290000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33335/loa-nghe-nhac-v_main_506_1020.png.webp",
                "Loa Nghe Nhạc và Karaoke Hi-Fi Paramax EURO 8 Limited Walnut là sự lựa chọn hoàn hảo cho dàn âm thanh cao cấp.",
                "A luxurious Hi-Fi and karaoke speaker with premium Walnut finish, crafted for audiophiles who demand exceptional sound."));
            products.add(mkProd(2,
                "Máy Chiếu UST Laser 4K UHD LG CineBeam HU915QE Premium",
                "LG CineBeam HU915QE Premium 4K UST Laser Projector",
                40999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35658/may-chieu-ust-l_main_514_1020.png.webp",
                "Máy chiếu UST Laser 4K UHD LG CineBeam HU915QE Premium là sự lựa chọn hoàn hảo cho không gian giải trí gia đình hiện đại.",
                "A premium 4K UST laser projector that transforms any wall into a stunning cinema screen from just inches away."));
            products.add(mkProd(2,
                "Máy Chiếu Xiaomi Smart Projector L1 Pro EU",
                "Xiaomi Smart Projector L1 Pro EU",
                35999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36687/may-chieu-xiaom_main_966_1020.png.webp",
                "Máy chiếu Xiaomi Smart Projector L1 Pro EU là lựa chọn lý tưởng dành cho những ai yêu thích xem phim.",
                "A smart laser projector with built-in content streaming and sharp image quality, perfect for movie enthusiasts."));
            products.add(mkProd(2,
                "Máy Chiếu Xgimi Mogo 4 Laser Full HD",
                "Xgimi Mogo 4 Laser Full HD Projector",
                31999000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_38385/may-chieu-xgimi-mogo-4-laser-full-hd-main-329579.webp",
                "Máy chiếu Xgimi Mogo 4 Laser Full HD thuộc phân khúc máy chiếu thông minh di động cao cấp.",
                "A portable Full HD laser smart projector combining on-the-go convenience with cinema-grade image quality."));

            // ===== Điện gia dụng (cat 3) =====
            products.add(mkProd(3,
                "Máy Lọc Nước RO Nóng Nguội Lạnh Hydrogen Sunhouse UltraPURE 11 Lõi SHA76226L",
                "Sunhouse UltraPURE 11-Stage Hot/Cold RO Water Purifier SHA76226L",
                6999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_37343/may-loc-nuoc-ro-ultrapure-sunhouse-11-loi-sha76226l-main--190.png",
                "Máy Lọc Nước RO Nóng Nguội Lạnh Hydrogen Sunhouse UltraPURE 11 Lõi SHA76226L nổi bật với thiết kế sang trọng, hệ thống lọc 11 lõi hiện đại.",
                "An 11-stage RO water purifier with hot/cold/cool dispensing and hydrogen enrichment for pure, mineral-rich drinking water."));
            products.add(mkProd(3,
                "Máy Lọc Nước RO Toshiba TWP-N2396SVN(W) 10 Lõi",
                "Toshiba 10-Stage RO Water Purifier TWP-N2396SVN(W)",
                10999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34379/may-loc-nuoc-ro-toshiba-twpn2396svnw-10-loi-main-34379.png",
                "Máy lọc nước RO Toshiba TWP-N2396SVN(W) với hệ thống 10 lõi lọc loại bỏ tạp chất, vi khuẩn và các chất độc hại trong nước.",
                "A 10-stage Toshiba RO water purifier that removes bacteria, toxins, and impurities to deliver clean and safe drinking water."));
            products.add(mkProd(3,
                "Nồi Cơm Điện Perfect PF-C101 1.2 Lít",
                "Perfect Electric Rice Cooker 1.2L PF-C101",
                399999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_32230/noi-com-dien-perfect-pfc101-12-lit-main-32230.png",
                "Nồi cơm điện Perfect PF-C101 với chức năng nấu cơm và giữ ấm, luôn mang đến những bữa cơm thơm ngon, nóng hổi.",
                "A compact and reliable 1.2L rice cooker with keep-warm function, perfect for couples and small families."));
            products.add(mkProd(3,
                "Nồi Cơm Điện Tử Kangaroo KG18DR9 1.8 Lít",
                "Kangaroo Smart Electric Rice Cooker 1.8L KG18DR9",
                599999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33781/noi-com-dien-tu_main_892_1020.png.webp",
                "Nồi cơm điện tử Kangaroo KG18DR9 sở hữu thiết kế bo tròn tinh tế và gam màu trắng hiện đại.",
                "A smart 1.8L rice cooker with an elegant rounded design and multiple cooking modes for perfect, fluffy rice every time."));
            products.add(mkProd(3,
                "Nồi Cơm Điện Sunhouse SHD8213 1.2 Lít",
                "Sunhouse Electric Rice Cooker 1.2L SHD8213",
                459999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34674/noi-com-dien-sunhouse-shd8213-12-lit-main-34674.png",
                "Nồi Cơm Điện Sunhouse SHD8213 1.2 Lít có thiết kế nhỏ gọn, hiện đại và trẻ trung với màu xanh tươi sáng.",
                "A compact and stylish 1.2L rice cooker in a vibrant blue finish, designed to brighten up any kitchen space."));
            products.add(mkProd(3,
                "Quạt Lỡ Senko LTS1636 - Đen Cam",
                "Senko Pedestal Fan LTS1636 Black/Orange",
                399999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33670/quat-lo-senko-lts1636-den-cam-main-33670.png",
                "Quạt lỡ Senko LTS1636 - Đen Cam có 7 cánh quạt, công suất 65W và 3 tốc độ gió phù hợp với nhiều nhu cầu làm mát.",
                "A 7-blade floor fan with 65W power and 3 speed settings for effective and flexible cooling in any room."));
            products.add(mkProd(3,
                "Quạt Treo Tường ASIAvina VY357690 - Trắng",
                "ASIAvina Wall Fan VY357690 White",
                789999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_30098/quat-treo-tuong-asiavina-vy357690-trang-main-30098.png",
                "Quạt treo tường Asiavina VY357690 giúp tiết kiệm không gian sống, làm mát diện rộng cực kỳ hiệu quả.",
                "A wall-mounted fan that saves floor space while delivering wide-area, efficient airflow for comfortable cooling."));
            products.add(mkProd(3,
                "Lò nướng Sanaky VH-3599S2D 35 lít",
                "Sanaky Electric Oven 35L VH-3599S2D",
                1999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_25903/lo-nuong-sanaky-vh3599s2d-35-lit-main-317097.webp",
                "Lò nướng Sanaky VH-3599S2D 35 lít có thiết kế đẹp mắt, tích hợp nhiều tính năng hiện đại.",
                "A 35-litre electric oven with elegant design and multiple baking functions for delicious home-cooked meals."));
            products.add(mkProd(3,
                "Lò nướng Sharp EO-A323RCSV-ST 32 lít",
                "Sharp Electric Oven 32L EO-A323RCSV-ST",
                1899999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_27363/lo-nuong-sharp-eoa323rcsvst-32-lit-main-27363.png",
                "Lò nướng Sharp EO-A323RCSV-ST 32 lít với thiết kế hiện đại, nhiều tính năng tiện lợi và giá thành hợp lý.",
                "A versatile 32-litre Sharp electric oven with a modern look and convenient features at an affordable price point."));
            products.add(mkProd(3,
                "Lò Nướng Simplehome TO-25G 25 Lít",
                "Simplehome Electric Oven 25L TO-25G",
                899999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36518/lo-nuong-simplehome-to25g-25-lit-main-327712.webp",
                "Lò Nướng Simplehome TO-25G 25 Lít nổi bật với thiết kế hiện đại, dung tích lý tưởng và công suất hoạt động mạnh mẽ.",
                "A powerful 25-litre electric oven with modern design, ideal as an everyday kitchen companion for quick and easy baking."));

            // ===== Điện thoại (cat 4) =====
            products.add(mkProd(4,
                "iPhone 17 Pro Max 256GB Cam",
                "iPhone 17 Pro Max 256GB Desert Titanium",
                35999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36996/iphone-17-pro-max-256gb-main--862.png",
                "iPhone 17 Pro Max 256GB mang đến trải nghiệm đỉnh cao với màn hình Super Retina XDR 6.9 inch và chip A19 Pro.",
                "Apple's most powerful iPhone featuring a 6.9-inch Super Retina XDR display, 48MP Fusion camera, and the blazing-fast A19 Pro chip."));
            products.add(mkProd(4,
                "Xiaomi Redmi Note 15",
                "Xiaomi Redmi Note 15 6GB/128GB",
                4999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_37488/xiaomi-redmi-note-15-6gb128gb-main--787.png",
                "Xiaomi Redmi Note 15 6GB 128GB với màn hình AMOLED 3200 nits, camera 108MP và pin 6000mAh.",
                "A mid-range powerhouse with a 3200-nit AMOLED display, 108MP main camera, and a massive 6000mAh battery for all-day use."));
            products.add(mkProd(4,
                "OPPO Reno15 5G (12GB+256GB)",
                "OPPO Reno15 5G 12GB/256GB",
                13999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_37483/oppo-reno15-5g-12gb256gb-main--603.png",
                "OPPO Reno15 5G 12GB 256GB với màn hình AMOLED 120Hz, pin 6500mAh và sạc nhanh 80W.",
                "A premium 5G smartphone featuring a smooth 120Hz AMOLED display, 6500mAh battery, and blazing 80W fast charging."));
            products.add(mkProd(4,
                "OPPO Reno14 F 5G (8GB+256GB)",
                "OPPO Reno14 F 5G 8GB/256GB",
                8890000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36626/oppo-reno14-f-5g-8gb256gb-main-36626.png",
                "OPPO Reno14 F 5G 8GB 256GB với thiết kế thời thượng, chip Snapdragon 6 Gen 1 và pin 6000mAh.",
                "A stylish 5G mid-ranger with a Snapdragon 6 Gen 1 chip, AI camera system, and a large 6000mAh battery."));
            products.add(mkProd(4,
                "Samsung Galaxy S25 Ultra 5G (12GB+256GB)",
                "Samsung Galaxy S25 Ultra 5G 12GB/256GB",
                28999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35843/samsung-galaxy-s25-ultra-5g-12gb256gb-main--759.png",
                "Samsung Galaxy S25 Ultra 256GB với hiệu năng mạnh mẽ vượt trội cùng nhiều tính năng Galaxy AI thông minh.",
                "Samsung's flagship powerhouse packed with Galaxy AI features, delivering next-level photography and performance for power users."));
            products.add(mkProd(4,
                "Samsung Galaxy A56 (8GB+128GB)",
                "Samsung Galaxy A56 8GB/128GB",
                9199999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35929/samsung-galaxy-a56-8gb128gb-main-35929.png",
                "Samsung Galaxy A56 8GB 128GB với màn hình 6.7 inch, chip Exynos 1580, pin 5000mAh và sạc nhanh 45W.",
                "A capable mid-range Galaxy with a 6.7-inch display, Exynos 1580 chip, 5000mAh battery, and 45W fast charging."));
            products.add(mkProd(4,
                "iPhone 15 128GB",
                "iPhone 15 128GB",
                19999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33035/iphone-15-128gb-main-33035.png",
                "iPhone 15 128GB với Dynamic Island, cổng USB-C và hệ thống camera nâng cấp đáng kể.",
                "A stylish iPhone 15 featuring Dynamic Island, USB-C connectivity, an upgraded main camera, and vibrant color choices."));
            products.add(mkProd(4,
                "iPhone 16 128GB",
                "iPhone 16 128GB",
                21999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35137/iphone-16-128gb-main-35137.png",
                "iPhone 16 128GB với thiết kế nhôm chuẩn hàng không vũ trụ, cụm camera kép đặt dọc và tính năng Apple Intelligence.",
                "The iPhone 16 features aerospace aluminum design, a vertical dual-camera layout, and powerful Apple Intelligence AI capabilities."));
            products.add(mkProd(4,
                "iPhone 14 128GB Chính hãng VN/A",
                "iPhone 14 128GB Vietnam Official",
                12999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_31414/iphone-14-128gb-chinh-hang-vna-main-322608.webp",
                "iPhone 14 128GB chính hãng VN/A với loạt nâng cấp về camera, hiệu năng và tính năng an toàn.",
                "Vietnam Official iPhone 14 128GB with upgraded cameras, strong performance, and new safety features including Emergency SOS."));
            products.add(mkProd(4,
                "Samsung Galaxy Z Flip7 (12GB+256GB)",
                "Samsung Galaxy Z Flip7 12GB/256GB",
                25999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36668/samsung-galaxy-_main_225_1020.png.webp",
                "Samsung Galaxy Z Flip7 12GB 256GB với thiết kế gập nhỏ gọn, màn hình phụ lớn nhất và Galaxy AI đột phá.",
                "A fashionable foldable with the largest cover screen ever, Galaxy AI integration, and a compact design for style-conscious users."));

            // ===== Sản phẩm khác (cat 5) =====
            products.add(mkProd(5,
                "Khóa Thông Minh ORBITA P78",
                "ORBITA P78 Smart Door Lock",
                2499999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36942/khoa-thong-minh_main_803_450.png.webp",
                "Khóa Thông Minh ORBITA P78 với thiết kế sang trọng, tính năng bảo mật cao và nhiều cách mở khóa linh hoạt.",
                "A feature-rich smart door lock with elegant design, advanced security, and multiple unlocking methods for modern homes."));
            products.add(mkProd(5,
                "Ổ Cắm Đa Năng 2USB 2M",
                "Multi-Function Power Strip 2USB 2M",
                210000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_26670/o-cam-da-nang-2usb-2m-main-317864.webp",
                "Ổ Cắm Đa Năng 2USB 2M tiện lợi với 2 cổng USB và dây dài 2 mét, phù hợp với mọi nhu cầu sử dụng.",
                "A convenient multi-function power strip with 2 USB ports and a 2-metre cord, ideal for charging multiple devices at once."));
            products.add(mkProd(5,
                "Ổ Cắm Điện NAKAGAMI 8 Lỗ Dây 3m",
                "Nakagami 8-Outlet Power Strip 3m",
                145000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_26811/o-cam-dien-nakagami-8-lo-day-3m-main-318005.webp",
                "Ổ cắm điện Nakagami 8 lỗ với 4 lỗ cắm 2 chấu và 4 lỗ cắm 3 chấu, khoảng cách chuẩn giữa các ổ.",
                "An 8-outlet power strip with a mix of 2-pin and 3-pin sockets and standard spacing, ideal for powering multiple devices."));
            products.add(mkProd(5,
                "Đèn sạc đa năng Sunhouse 360 Led SHE-6037LA",
                "Sunhouse 360 LED Rechargeable Emergency Lamp SHE-6037LA",
                167000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_26616/den-tich-dien-d_main_202_1020.png.webp",
                "Đèn sạc đa năng Sunhouse 360 Led SHE-6037LA cung cấp ánh sáng toàn diện 360 độ khi mất điện.",
                "A rechargeable 360° LED emergency light that provides reliable, all-around illumination whenever you need it most."));
            products.add(mkProd(5,
                "Đèn pin tay cầm Sunhouse SHE-4111",
                "Sunhouse Handheld Flashlight SHE-4111",
                60000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_26210/den-pin-tay-cam_main_554_1020.png.webp",
                "Đèn pin tay cầm Sunhouse SHE-4111 nhỏ gọn, LED không gây hại mắt, chiếu sáng lên đến 4 giờ.",
                "A compact LED flashlight with eye-safe lighting and up to 4 hours of runtime in low-light mode for versatile everyday use."));
            products.add(mkProd(5,
                "Đèn Bàn Bảo Vệ Thị Lực Điện Quang ĐQ ĐQ DKL14 G B",
                "Dien Quang Eye Protection Desk Lamp DKL14 G B",
                249000,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_31387/den-ban-bao-ve-thi-luc-dien-quang-dq-dq-dkl14-g-b-main-31387.png",
                "Đèn Bàn Bảo Vệ Thị Lực Điện Quang DKL14 G B giảm mỏi mắt, phù hợp cho học tập và làm việc lâu dài.",
                "An eye-protection desk lamp designed to reduce eye strain, perfect for long study or work sessions."));
            products.add(mkProd(5,
                "Máy Khoan Búa Bosch GBH 2-26 DRE",
                "Bosch GBH 2-26 DRE Rotary Hammer Drill",
                3999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35990/may-khoan-bua-bosch-gbh-226-dre-main-35990.png",
                "Máy Khoan Búa Bosch GBH 2-26 DRE nhỏ gọn, mạnh mẽ, khoan được bê tông, gỗ và thép.",
                "A powerful yet compact Bosch rotary hammer drill capable of drilling through concrete, wood, and steel with ease."));
            products.add(mkProd(5,
                "Bộ Dụng Cụ 41 Món Bosch",
                "Bosch 41-Piece Accessories Set",
                7999999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35992/bo-dung-cu-41-m_main_530_1020.png.webp",
                "Bộ Dụng Cụ 41 Món Bosch làm từ thép hợp kim cao cấp, bền bỉ và chống han gỉ.",
                "A 41-piece Bosch accessories set made from high-grade alloy steel, rust-resistant and built for professional and DIY use."));
            products.add(mkProd(5,
                "Máy phun xịt cao áp Karcher K 2 Power Control Car *EU Và Phụ Kiện 1.4 kW",
                "Karcher K2 Power Control Car High-Pressure Washer 1.4kW",
                3599999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_27328/may-phun-xit-ca_main_864_1020.png.webp",
                "Máy phun xịt cao áp Karcher K 2 Power Control Car 1.4 kW với nhiều phụ kiện đi kèm, thích hợp làm sạch xe, sân và nhà.",
                "A 1.4kW high-pressure car washer kit with accessories included, great for cleaning vehicles, patios, and home surfaces."));
            products.add(mkProd(5,
                "Máy phun xịt cao áp Karcher K 2 Horizontal *KAP 1.4 kW",
                "Karcher K2 Horizontal High-Pressure Washer 1.4kW",
                2599999,
                "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_27325/may-phun-xit-ca_main_463_1020.png.webp",
                "Máy phun xịt cao áp K 2 Horizontal 1.4 kW nhỏ gọn, dây dài 6m, dễ cất trữ và sử dụng.",
                "A compact 1.4kW horizontal pressure washer with a 6-metre hose for wide-area exterior cleaning, easy to store."));

            shopDao().insertProducts(products);
        }

        // Seed sample notifications if table is empty
        if (shopDao().getGlobalNotifCount() == 0) {
            seedSampleNotifications();
        }
    }

    private void seedSampleNotifications() {
        String[] types = {"SYSTEM_WELCOME", "PROMO_FLASH_SALE", "PROMO_NEW_ARRIVAL"};
        String[] dates = {"01/01/2025 09:00", "10/06/2025 12:00", "15/06/2025 10:00"};
        for (int i = 0; i < types.length; i++) {
            Notification n = new Notification();
            n.user_id = 0;
            n.type = types[i];
            n.extra_data = "";
            n.timestamp = dates[i];
            n.is_read = 0;
            shopDao().insertNotification(n);
        }
    }
}
