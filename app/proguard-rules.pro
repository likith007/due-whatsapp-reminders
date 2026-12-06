# Keep POI classes referenced reflectively
-keep class org.apache.poi.** { *; }
-keep class org.apache.xmlbeans.** { *; }
-keep class org.openxmlformats.** { *; }
-keep class schemaorg_apache_xmlbeans.** { *; }
-dontwarn aavax.**
-dontwarn java.awt.**
-dontwarn javax.**
-dontwarn org.apache.**
