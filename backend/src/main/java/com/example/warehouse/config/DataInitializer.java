package com.example.warehouse.config;

import com.example.warehouse.model.Inventory;
import com.example.warehouse.model.Product;
import com.example.warehouse.model.Store;
import com.example.warehouse.model.User;
import com.example.warehouse.repository.InventoryRepository;
import com.example.warehouse.repository.ProductRepository;
import com.example.warehouse.repository.StoreRepository;
import com.example.warehouse.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public DataInitializer(UserRepository userRepository,
                           StoreRepository storeRepository,
                           ProductRepository productRepository,
                           InventoryRepository inventoryRepository) {
        this.userRepository = userRepository;
        this.storeRepository = storeRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return; // 已有数据，不再初始化
        }

        // 用户
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword("admin123"); // 简化：明文保存，实际项目请加密
        userRepository.save(admin);

        // 门店
        Store s1 = new Store();
        s1.setName("一号门店");
        Store s2 = new Store();
        s2.setName("二号门店");
        storeRepository.save(s1);
        storeRepository.save(s2);

        // 商品（与前端 pic 目录中的 9 个货物保持一致）
        Product cola = new Product();
        cola.setName("可乐");
        cola.setSku("COLA");
        cola.setUnit("瓶");

        Product water = new Product();
        water.setName("水");
        water.setSku("WATER");
        water.setUnit("瓶");

        Product sandal = new Product();
        sandal.setName("凉鞋");
        sandal.setSku("FOOT001");
        sandal.setUnit("双");

        Product shoe = new Product();
        shoe.setName("鞋子");
        shoe.setSku("SHOE001");
        shoe.setUnit("双");

        Product sock = new Product();
        sock.setName("袜子");
        sock.setSku("SOCK001");
        sock.setUnit("双");

        Product hat = new Product();
        hat.setName("帽子");
        hat.setSku("HAT001");
        hat.setUnit("顶");

        Product coat = new Product();
        coat.setName("外套");
        coat.setSku("COAT001");
        coat.setUnit("件");

        Product skirt = new Product();
        skirt.setName("裙子");
        skirt.setSku("SKIRT001");
        skirt.setUnit("件");

        Product doll = new Product();
        doll.setName("玩偶");
        doll.setSku("DOLL001");
        doll.setUnit("个");

        productRepository.save(cola);
        productRepository.save(water);
        productRepository.save(sandal);
        productRepository.save(shoe);
        productRepository.save(sock);
        productRepository.save(hat);
        productRepository.save(coat);
        productRepository.save(skirt);
        productRepository.save(doll);

        // 库存（两家门店使用不同但大致相近的数量）
        saveInventory(s1, cola, 120);
        saveInventory(s1, water, 200);
        saveInventory(s1, sandal, 60);
        saveInventory(s1, shoe, 80);
        saveInventory(s1, sock, 150);
        saveInventory(s1, hat, 90);
        saveInventory(s1, coat, 40);
        saveInventory(s1, skirt, 55);
        saveInventory(s1, doll, 35);

        saveInventory(s2, cola, 90);
        saveInventory(s2, water, 160);
        saveInventory(s2, sandal, 40);
        saveInventory(s2, shoe, 50);
        saveInventory(s2, sock, 120);
        saveInventory(s2, hat, 70);
        saveInventory(s2, coat, 35);
        saveInventory(s2, skirt, 40);
        saveInventory(s2, doll, 25);
    }

    private void saveInventory(Store store, Product product, int quantity) {
        Inventory inv = new Inventory();
        inv.setStore(store);
        inv.setProduct(product);
        inv.setQuantity(quantity);
        inventoryRepository.save(inv);
    }
}

