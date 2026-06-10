package com.example.bandodientu.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.bandodientu.model.Category;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.model.User;
import com.example.bandodientu.model.Wishlist;
import java.util.ArrayList;
import java.util.List;

// exportSchema = false để mất cảnh báo vàng
@Database(entities = {User.class, Category.class, Product.class, Order.class, OrderDetail.class, Wishlist.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;
    public abstract ShopDao shopDao();

    // Hàm này giúp lấy database ở bất cứ đâu trong app mà không bị tạo mới lãng phí
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "electronic_shop_db")
                    .fallbackToDestructiveMigration() // Tự động xóa/tạo lại nếu ông đổi cấu trúc bảng
                    .allowMainThreadQueries() // Cho phép chạy thử trên luồng chính để test nhanh
                    .build();
            instance.seedData();
        }
        return instance;
    }

    private void seedData() {
        if (shopDao().getAllCategories().isEmpty()) {
            List<Category> categories = new ArrayList<>();
            
            Category c1 = new Category(); 
            c1.name = "Điện lạnh"; 
            c1.image = "https://png.pngtree.com/png-vector/20250725/ourlarge/pngtree-silver-premium-refrigerator-freezer-cutout-image-png-image_16862300.webp";
            
            Category c2 = new Category(); 
            c2.name = "Điện tử"; 
            c2.image = "https://png.pngtree.com/png-clipart/20250416/original/pngtree-ultra-hd-smart-tv-with-scenic-landscape-display-png-image_20692832.png";
            
            Category c3 = new Category(); 
            c3.name = "Điện gia dụng"; 
            c3.image = "https://png.pngtree.com/png-clipart/20250308/original/pngtree-modern-stainless-steel-electric-oven-with-open-door-png-image_20600391.png";
            
            Category c4 = new Category(); 
            c4.name = "Điện thoại"; 
            c4.image = "https://png.pngtree.com/png-clipart/20240321/original/pngtree-smart-phone-mockup-png-png-image_14640632.png";
            
            Category c5 = new Category(); 
            c5.name = "Sản phẩm khác"; 
            c5.image = "https://cdn-icons-png.flaticon.com/512/570/570223.png";

            categories.add(c1); categories.add(c2); categories.add(c3); 
            categories.add(c4); categories.add(c5);
            shopDao().insertCategories(categories);

            // Seed Admin Account
            User admin = new User();
            admin.full_name = "Admin Manager";
            admin.email = "admin@gmail.com";
            admin.password = "admin123";
            admin.role = 1; // Admin role
            shopDao().insertUser(admin);

            List<Product> products = new ArrayList<>();
            // Category IDs: 1: Điện lạnh, 2: Điện tử, 3: Điện gia dụng, 4: Điện thoại, 5: Sản phẩm khác

            // Thêm các sản phẩm thủ công của bạn (ID 1 cho Điện lạnh, ID 2 cho Điện tử)
            products.add(new Product(1, "Tủ Lạnh Panasonic Inverter 540 Lít NR-YW590YHHV", 30999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_28210/tu-lanh-panasonic-inverter-540-lit-nryw590yhhv-main--553.png", "Nếu bạn đang tìm kiếm một chiếc tủ lạnh cao cấp, dung tích lớn, thì tủ lạnh Panasonic Inverter 540 Lít NR-YW590YHHV là một lựa chọn hợp lý."));
            products.add(new Product(1, "Tủ Lạnh Panasonic Inverter 495 Lít PRIME+ Edition NR-CW530HVK9", 60999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36841/tu-lanh-panasonic-inverter-495-lit-prime-edition-nrcw530hvk9-main--225.png", "Tủ Lạnh Panasonic Inverter 495 Lít PRIME+ Edition NR-CW530HVK9 là sự kết hợp hoàn hảo giữa thiết kế hiện đại và công nghệ bảo quản thực phẩm tiên tiến."));
            products.add(new Product(1, "Tủ Lạnh LG Inverter 635 Lít GR-G257SV", 50999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33969/tu-lanh-lg-inverter-635-lit-grg257sv-main--19.png", "Tủ Lạnh LG Inverter 635 Lít GR-G257SV không chỉ là một thiết bị tiện ích mà còn là điểm nhấn sang trọng trong không gian bếp"));
            products.add(new Product(1, "Máy Giặt Panasonic Inverter 10.5 Kg NA-V105FC1LV", 8999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36616/may-giat-panasonic-inverter-105-kg-nav105fc1lv-main-327810.webp", "Máy Giặt Panasonic Inverter 10.5 Kg NA-V105FC1LV sở hữu thiết kế lồng ngang hiện đại, tích hợp nhiều chương trình giặt tiện lợi."));
            products.add(new Product(1, "Máy Giặt Toshiba Inverter 10.5 Kg TW-BL115A2V(SS)", 6999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_29430/may-giat-toshiba-inverter-105-kg-twbl115a2vss-main--323.png", "Máy giặt Toshiba Inverter 10.5 Kg TW-BL115A2V(SS) sở hữu thiết kế hiện đại, được trang bị công nghệ giặt Greatwaves tạo sóng nước mạnh mẽ giúp đánh bay mọi vết bẩn cứng đầu."));
            products.add(new Product(1, "Máy Giặt Simplehome Inverter 12 Kg TWF120", 7899999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_38451/may-giat-simplehome-inverter-12-kg-twf120-main-329645.webp", "Máy Giặt Simplehome Inverter 12 Kg TWF120 giúp xử lý lượng đồ \"khủng\" mỗi ngày mà vẫn tối ưu chi phí điện năng hiệu quả cho các gia đình đông thành viên"));
            products.add(new Product(1, "Tủ Đông Sanaky 100 Lít VH-150HY2", 5999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_25217/tu-dong-sanaky-100-lit-vh150hy2-main-25217.png", "Tủ Đông Sanaky 100 Lít VH-150HY2 là dòng tủ đông cỡ nhỏ được đông đảo người dùng yêu thích nhờ thiết kế hiện đại, công nghệ làm lạnh 360 độ."));
            products.add(new Product(1, "Tủ Đông Mát Darling 230 Lít DMF-2688W2", 4699999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_32906/tu-dong-mat-darling-230-lit-dmf2688w2-main-32906.png", "Tủ Đông Mát Darling 230 Lít DMF-2688W2 có 1 ngăn đông và 1 ngăn mát cho phép người dùng tối ưu việc lưu trữ thực phẩm."));
            products.add(new Product(1, "Tủ Đông Mát Sanaky 220 Lít VH-2899W2KD", 63999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33202/tu-dong-mat-sanaky-220-lit-vh2899w2kd-main-33202.png", "Tủ Đông Mát Sanaky 220 Lít VH-2899W2KD mang đến hiệu suất làm lạnh vượt trội với công nghệ hiện đại, giúp giữ thực phẩm luôn tươi ngon."));
            products.add(new Product(1, "Máy Lạnh Panasonic Inverter 1 Hp CU/CS-PU9CKH-8D", 16999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_37736/may-lanh-panasonic-inverter-1-hp-cucspu9ckh8d-main--50.png", "Máy Lạnh Panasonic Inverter 1 Hp CU/CS-PU9CKH-8D là giải pháp làm mát tối ưu, kết hợp hài hòa giữa hiệu năng mạnh mẽ và khả năng tiết kiệm điện vượt trội."));
            products.add(new Product(1, "Máy Lạnh Samsung Inverter 1 Hp AR10DYHZAWKNSV", 8999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34168/may-lanh-samsung-inverter-1-hp-ar10dyhzawknsv-main-34168.png", "Máy Lạnh Samsung Inverter 1 Hp AR10DYHZAWKNSV có khả năng làm lạnh nhanh cho toàn căn phòng nhờ trang bị công nghệ Fast Cooling."));
            products.add(new Product(1, "Máy Lạnh Daikin Inverter 1 Hp FTKM25AVMV", 12999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_37743/may-lanh-daikin-inverter-1-hp-ftkm25avmv-main-328937.webp", "Máy Lạnh Daikin Inverter 1 Hp FTKM25AVMV nổi bật với công nghệ Inverter giúp tiết kiệm điện và vận hành êm ái, kết hợp luồng gió 3D phân bổ hơi lạnh đồng đều."));

            products.add(new Product(2, "Sony BRAVIA 3 LED 4K 55 Inch K-55S30", 17990000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34471/sony-bravia-3-led-4k-55-inch-k55s30-main--407_450.png.webp", "Google Tivi Sony 4K 55 Inch K-55S30 hiện đại..."));
            products.add(new Product(2, "Smart Tivi LG OLED AI 4K 55 Inch OLED55B6PSA", 27990000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_38032/smart-tivi-lg-oled-ai-4k-55-inch-oled55b6psa-main--759_450.png.webp", "TV LG thông minh tích hợp nhiều tính năng nổi bật"));
            products.add(new Product(2, "Sony BRAVIA 8 OLED 4K 55 Inch K-55XR80", 38990000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34685/sony-bravia-8-oled-4k-55-inch-k55xr80-main--607_450.png.webp", "Google Tivi OLED Sony 4K 55 Inch K-55XR80 sở hữu vẻ đẹp hài hòa..."));
            products.add(new Product(2, "Loa Kéo Nanomax K-1200", 5790000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34114/loa-keo-nanomax-k1200-main-34114_450.png.webp", "Loa kéo âm thanh mạnh mẽ"));
            products.add(new Product(2, "Loa Kéo Nanomax K-18X5", 9696000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_32621/loa-keo-nanomax-k18x5-main-32621_450.png.webp", "Loa kéo Nanomax K-18X5 là dòng loa chất lượng đến từ thương hiệu Nanomax uy tín trên thị trường điện tử Việt Nam."));
            products.add(new Product(2, "Loa Thùng Boston Audio BA-500V", 8799000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36863/loa-thung-bosto_main_800_1020.png.webp", "Một chiếc loa tốt không chỉ tái tạo âm nhạc một cách trung thực mà còn phải mang lại cảm xúc trọn vẹn"));
            products.add(new Product(2, "Loa Nghe Nhạc và Karaoke Hi-Fi PARAMAX EURO 8 Limited (Walnut)", 13290000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33335/loa-nghe-nhac-v_main_506_1020.png.webp", "Loa Nghe Nhạc và Karaoke Hi-Fi Paramax EURO 8 Limited Walnut là sự lựa chọn hoàn hảo cho dàn âm thanh cao cấp"));
            products.add(new Product(2, "Máy Chiếu UST Laser 4K UHD LG CineBeam HU915QE Premium", 40999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35658/may-chieu-ust-l_main_514_1020.png.webp", "Máy chiếu UST Laser 4K UHD LG CineBeam HU915QE Premium là sự lựa chọn hoàn hảo cho không gian giải trí gia đình hiện đại"));
            products.add(new Product(2, "Máy Chiếu Xiaomi Smart Projector L1 Pro EU", 35999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36687/may-chieu-xiaom_main_966_1020.png.webp", "Máy chiếu Xiaomi Smart Projector L1 Pro EU là lựa chọn lý tưởng dành cho những ai yêu thích xem phim"));
            products.add(new Product(2, "Máy Chiếu Xgimi Mogo 4 Laser Full HD", 31999000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_38385/may-chieu-xgimi-mogo-4-laser-full-hd-main-329579.webp", "Máy chiếu Xgimi Mogo 4 Laser Full HD thuộc phân khúc máy chiếu thông minh di động cao cấp"));

            products.add(new Product(3, "Máy Lọc Nước RO Nóng Nguội Lạnh Hydrogen Sunhouse UltraPURE 11 Lõi SHA76226L", 6999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_37343/may-loc-nuoc-ro-ultrapure-sunhouse-11-loi-sha76226l-main--190.png", "Máy Lọc Nước RO Nóng Nguội Lạnh Hydrogen Sunhouse UltraPURE 11 Lõi SHA76226L nổi bật với thiết kế sang trọng, hệ thống lọc 11 lõi hiện đại cùng công nghệ UltraPURE giúp loại bỏ tạp chất tối ưu và bổ sung khoáng chất thiết yếu cho nước sau lọc."));
            products.add(new Product(3, "Máy Lọc Nước RO Toshiba TWP-N2396SVN(W) 10 Lõi", 10999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34379/may-loc-nuoc-ro-toshiba-twpn2396svnw-10-loi-main-34379.png", "Máy lọc nước RO Toshiba TWP-N2396SVN(W) với hệ thống 11 bước lọc, máy có thể loại bỏ tạp chất, vi khuẩn và các chất độc hại trong nước, mang đến nguồn nước tinh khiết và an toàn cho sức khỏe người sử dụng."));
            products.add(new Product(3, "Nồi Cơm Điện Perfect PF-C101 1.2 Lít", 399999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_32230/noi-com-dien-perfect-pfc101-12-lit-main-32230.png", "Nồi cơm điện Perfect PF-C101 với chức năng nấu cơm và giữ ấm, luôn mang đến những bữa cơm thơm ngon, nóng hổi để phục vụ cả gia đình thân yêu của bạn."));
            products.add(new Product(3, "Nồi Cơm Điện Tử Kangaroo KG18DR9 1.8 Lít", 599999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33781/noi-com-dien-tu_main_892_1020.png.webp", "Nồi cơm điện tử Kangaroo KG18DR9 là sản phẩm đến từ thương hiệu Kangaroo của Việt Nam. Nồi sở hữu thiết kế bo tròn tinh tế và gam màu trắng hiện đại góp phần làm đẹp cho không gian bếp của bạn."));
            products.add(new Product(3, "Nồi Cơm Điện Sunhouse SHD8213 1.2 Lít", 459999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_34674/noi-com-dien-sunhouse-shd8213-12-lit-main-34674.png", "Nồi Cơm Điện Sunhouse SHD8213 1.2 Lít có thiết kế nhỏ gọn, hiện đại và trẻ trung, phù hợp với mọi không gian bếp. Nồi có màu xanh tươi sáng, tạo điểm nhấn cho gian bếp của bạn."));
            products.add(new Product(3, "Quạt Lỡ Senko LTS1636 - Đen Cam", 399999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33670/quat-lo-senko-lts1636-den-cam-main-33670.png", "Quạt lỡ Senko LTS1636 - Đen Cam có thể tạo ra luồng gió mát nhanh chóng nhờ vào 7 cánh quạt, hoạt động với công suất mạnh mẽ 65W và 3 tốc độ gió phù hợp với nhiều nhu cầu làm mát khác nhau."));
            products.add(new Product(3, "Quạt Treo Tường ASIAvina VY357690 - Trắng", 789999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_30098/quat-treo-tuong-asiavina-vy357690-trang-main-30098.png", "Quạt treo tường Asiavina VY357690 - Trắng sở hữu thiết kế dạng quạt treo tiện lợi cho người dùng. Sản phẩm giúp tiết kiệm tối đa không gian sống, làm mát diện rộng cực kỳ hiệu quả."));
            products.add(new Product(3, "Lò nướng Sanaky VH-3599S2D 35 lít", 1999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_25903/lo-nuong-sanaky-vh3599s2d-35-lit-main-317097.webp", "Lò nướng Sanaky VH-3599S2D 35 lít có thiết kế đẹp mắt, trang nhã tích hợp cùng nhiều tính năng hiện đại, giúp người dùng dễ dàng chế biến các món nướng thơm ngon và hấp dẫn."));
            products.add(new Product(3, "Lò nướng Sharp EO-A323RCSV-ST 32 lít", 1899999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_27363/lo-nuong-sharp-eoa323rcsvst-32-lit-main-27363.png", "Lò nướng Sharp EO-A323RCSV-ST 32 lít với thiết kế hiện đại, sang trọng, cùng nhiều tính năng tiện lợi và giá thành hợp lý, sản phẩm này hứa hẹn sẽ trở thành một trợ thủ đắc lực cho mọi gian bếp."));
            products.add(new Product(3, "Lò Nướng Simplehome TO-25G 25 Lít", 899999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36518/lo-nuong-simplehome-to25g-25-lit-main-327712.webp", "Lò Nướng Simplehome TO-25G 25 Lít nổi bật với thiết kế hiện đại, dung tích lý tưởng và công suất hoạt động mạnh mẽ. Đây chính là sản phẩm mang đến trải nghiệm sử dụng tiện lợi, tối ưu, là “trợ thủ đắc lực” cho quá trình nấu nướng của bạn."));

            products.add(new Product(4, "iPhone 17 Pro Max 256GB Cam", 35999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36996/iphone-17-pro-max-256gb-main--862.png", "iPhone 17 Pro Max 256GB mang đến trải nghiệm đỉnh cao với thiết kế nhôm nguyên khối cao cấp, màn hình Super Retina XDR 6.9 inch sống động, hệ thống camera 48MP Fusion tiên tiến và hiệu năng mạnh mẽ từ chip A19 Pro."));
            products.add(new Product(4, "Xiaomi Redmi Note 15", 4999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_37488/xiaomi-redmi-note-15-6gb128gb-main--787.png", "Xiaomi Redmi Note 15 6GB 128GBgây ấn tượng mạnh mẽ với màn hình AMOLED 3200 nits siêu sáng, camera chính độ phân giải cao 108MP và đặc biệt là viên pin dung lượng lớn 6000mAh."));
            products.add(new Product(4, "OPPO Reno15 5G (12GB+256GB)", 13999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_37483/oppo-reno15-5g-12gb256gb-main--603.png", "OPPO Reno15 5G 12GB 256GB là chiếc smartphone nổi bật với thiết kế sang trọng, màn hình AMOLED 120Hz mượt mà, hiệu năng ổn định cùng viên pin dung lượng lớn 6500mAh và sạc nhanh 80W vượt trội."));
            products.add(new Product(4, "OPPO Reno14 F 5G (8GB+256GB)", 8890000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36626/oppo-reno14-f-5g-8gb256gb-main-36626.png", "OPPO Reno14 F 5G 8GB 256GB là chiếc smartphone tầm trung nổi bật với thiết kế thời thượng, pin dung lượng lớn 6000mAh, hiệu năng mạnh mẽ từ chip Snapdragon 6 Gen 1 và hệ thống camera AI tiên tiến."));
            products.add(new Product(4, "Samsung Galaxy S25 Ultra 5G (12GB+256GB)", 28999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35843/samsung-galaxy-s25-ultra-5g-12gb256gb-main--759.png", "Samsung Galaxy S25 Ultra 256GB là chiếc smartphone cao cấp với thiết kế đẹp mắt, hiệu năng mạnh mẽ vượt trội cùng nhiều tính năng Galaxy AI thông minh. Đây chính là người bạn đồng hành đẳng cấp sẽ nâng tầm cuộc sống của bạn."));
            products.add(new Product(4, "Samsung Galaxy A56 (8GB+128GB)", 9199999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35929/samsung-galaxy-a56-8gb128gb-main-35929.png", "Samsung Galaxy A56 8GB 128GB là mẫu Smartphone thuộc Galaxy A series được trình làng tại thị trường Việt Nam vào ngày 02/03/2025. Sản phẩm gây ấn tượng khi sở hữu các thông số nổi bật như màn hình 6.7 inch, độ sáng 1200 nits, chip Exynos 1580, pin 5000mAh, sạc nhanh 45W,..."));
            products.add(new Product(4, "iPhone 15 128GB", 19999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_33035/iphone-15-128gb-main-33035.png", "iPhone 15 128GB vừa ra mắt trên toàn cầu đã trở thành tâm điểm chú ý của nhiều người dùng với vẻ ngoài siêu cuốn hút cùng loạt nâng cấp mới về cấu hình lẫn khả năng quay - chụp."));
            products.add(new Product(4, "iPhone 16 128GB", 21999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35137/iphone-16-128gb-main-35137.png", "iPhone 16 128GB có thiết kế bền bỉ, cứng cáp nhờ được chế tác từ chất liệu nhôm chuẩn hàng không vũ trụ. Bên cạnh đó, điện thoại còn vô cùng phá cách với cụm camera kép đặt dọc nằm trong mô-đun hình elip ở mặt lưng. Đây là điểm hoàn toàn mới so với dòng iPhone 15 tiền nhiệm."));
            products.add(new Product(4, "iPhone 14 128GB Chính hãng VN/A", 12999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_31414/iphone-14-128gb-chinh-hang-vna-main-322608.webp", "Chiếc điện thoại “siêu phẩm” đáng mong chờ nhất năm có thể gọi tên phiên bản iPhone 14 128GB đã chính thức lộ diện tại sự kiện Apple 2022, hé lộ hàng loạt những nâng cấp mới mẻ, ấn tượng."));
            products.add(new Product(4, "Samsung Galaxy Z Flip7 (12GB+256GB)", 25999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36668/samsung-galaxy-_main_225_1020.png.webp", "Samsung Galaxy Z Flip7 12GB 256GB mang đến trải nghiệm điện thoại gập thời trang, với thiết kế nhỏ gọn, màn hình phụ lớn nhất từ trước đến nay, hiệu năng vượt trội và tích hợp Galaxy AI đột phá. Galaxy Z Flip7 là lựa chọn hoàn hảo cho những ai yêu thích phong cách cá tính, sáng tạo và công nghệ tiên tiến."));

            products.add(new Product(5, "Khóa Thông Minh ORBITA P78", 2499999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_36942/khoa-thong-minh_main_803_450.png.webp", "Trong thời đại công nghệ phát triển, nhu cầu về một giải pháp khóa cửa vừa an toàn, vừa tiện lợi ngày càng được người dùng quan tâm. Khóa Thông Minh ORBITA P78 với thiết kế sang trọng, tính năng bảo mật cao và cách mở khóa linh hoạt."));
            products.add(new Product(5, "Ổ Cắm Đa Năng 2USB 2M", 210000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_26670/o-cam-da-nang-2usb-2m-main-317864.webp", "Ổ Cắm Đa Năng 2USB 2M phù hợp với tài chính của bạn."));
            products.add(new Product(5, "Ổ Cắm Điện NAKAGAMI 8 Lỗ Dây 3m", 145000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_26811/o-cam-dien-nakagami-8-lo-day-3m-main-318005.webp", "Ổ cắm điện Nakagami bao gồm 4 lỗ cắm 2 chấu và 4 lỗ cắm 3 chấu, khoảng cách giữa các ổ cắm chuẩn, cho bạn sử dụng được nhiều thiết bị cùng một lúc."));
            products.add(new Product(5, "Đèn sạc đa năng Sunhouse 360 Led SHE-6037LA", 167000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_26616/den-tich-dien-d_main_202_1020.png.webp", "Đèn sạc đa năng Sunhouse 360 Led SHE-6037LA là lựa chọn số 1 trong trường hợp cần ánh sáng."));
            products.add(new Product(5, "Đèn pin tay cầm Sunhouse SHE-4111", 60000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_26210/den-pin-tay-cam_main_554_1020.png.webp", "Đèn pin tay cầm Sunhouse SHE-4111 vói thiết kế nhỏ gọn, sử dụng ánh đèn LED không gây hại mắt, cùng thời gian chiếu sáng lên đến 4 giờ ở chế độ ánh sáng nhẹ, giúp bạn sử dụng tiện lợi trong nhiều trường hợp."));
            products.add(new Product(5, "Đèn Bàn Bảo Vệ Thị Lực Điện Quang ĐQ ĐQ DKL14 G B", 249000, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_31387/den-ban-bao-ve-thi-luc-dien-quang-dq-dq-dkl14-g-b-main-31387.png", "Đèn Bàn Bảo Vệ Thị Lực Điện Quang ĐQ ĐQ DKL14 G B tiện lợi, dễ dùng."));
            products.add(new Product(5, "Máy Khoan Búa Bosch GBH 2-26 DRE", 3999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35990/may-khoan-bua-bosch-gbh-226-dre-main-35990.png", "Máy Khoan Búa Bosch GBH 2-26 DRE là một công cụ mạnh mẽ và linh hoạt, được thiết kế để đáp ứng nhu cầu của người dùng chuyên nghiệp. Thiết kế nhỏ gọn, trọng lượng nhẹ, dễ dàng thao tác và di chuyển. Khoan được trên nhiều loại vật liệu, kể cả bê tông cốt thép, gỗ và thép."));
            products.add(new Product(5, "Bộ Dụng Cụ 41 Món Bosch", 7999999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_35992/bo-dung-cu-41-m_main_530_1020.png.webp", "Bộ Dụng Cụ 41 Món Bosch phù hợp cho những người thợ chuyên nghiệp hoặc công việc sửa chữa tại nhà. Bộ Dụng Cụ 41 Món Bosch được làm từ thép hợp kim cao cấp có độ bền cao, chống han gỉ và chống oxy hóa, tăng thời gian sử dụng lâu dài hơn."));
            products.add(new Product(5, "Máy phun xịt cao áp Karcher K 2 Power Control Car *EU Và Phụ Kiện 1.4 kW", 3599999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_27328/may-phun-xit-ca_main_864_1020.png.webp", "Máy phun xịt cao áp Karcher K 2 Power Control Car *EU và phụ kiện 1.4 kW tích hợp nhiều phụ kiện đi kèm, thích hợp dùng để làm sạch các vết bẩn xung quanh ngôi nhà, trong sân vườn, xe máy…"));
            products.add(new Product(5, "Máy phun xịt cao áp Karcher K 2 Horizontal *KAP 1.4 kW", 2599999, "https://cdn11.dienmaycholon.vn/filewebdmclnew/DMCL21/Picture//Apro/Apro_product_27325/may-phun-xit-ca_main_463_1020.png.webp", "Máy phun xịt cao áp K 2 Horizontal *KAP 1.4 kW nhỏ gọn, tiện lợi, dễ dàng cất trữ. Chiều dài dây được cải thiện hơn lên đến 6m, nâng cao diện tích làm sạch bề mặt."));


            shopDao().insertProducts(products);
        }
    }
}