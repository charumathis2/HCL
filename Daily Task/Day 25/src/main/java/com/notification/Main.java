
package com.notification;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {

    public static void main(String[] args) {

        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        System.out.println("Application Name: " +
                context.getBean("applicationName", String.class));

        System.out.println("\n--- Notification Demo ---");

        NotificationService service =
                context.getBean(NotificationService.class);

        service.sendNotifications();

        System.out.println("\n--- Singleton Scope ---");

        SingletonBean s1 = context.getBean(SingletonBean.class);
        SingletonBean s2 = context.getBean(SingletonBean.class);

        System.out.println("Singleton 1: " + System.identityHashCode(s1));
        System.out.println("Singleton 2: " + System.identityHashCode(s2));

        System.out.println("\n--- Prototype Scope ---");

        PrototypeBean p1 = context.getBean(PrototypeBean.class);
        PrototypeBean p2 = context.getBean(PrototypeBean.class);

        System.out.println("Prototype 1: " + System.identityHashCode(p1));
        System.out.println("Prototype 2: " + System.identityHashCode(p2));

        context.close();
    }
}
