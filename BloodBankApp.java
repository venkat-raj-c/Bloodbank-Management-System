// Source code is decompiled from a .class file using FernFlower decompiler (from Intellij IDEA).
import java.io.PrintStream;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public class BloodBankApp {
   static final String JDBC_URL = "jdbc:mysql://localhost:3306/bloodbank";
   static final String JDBC_USER = "root";
   static final String JDBC_PASS = "";
   static Scanner sc;
   static Random rnd;

   public BloodBankApp() {
   }

   static Connection connectDB() {
      try {
         return DriverManager.getConnection("jdbc:mysql://localhost:3306/bloodbank", "root", "");
      } catch (SQLException var1) {
         System.out.println("Database connection failed: " + var1.getMessage());
         return null;
      }
   }

   public static void main(String[] var0) {
      try {
         Connection var1 = connectDB();

         label54: {
            try {
               if (var1 == null) {
                  System.out.println("Exiting due to DB connection failure.");
                  break label54;
               }

               System.out.println("Connected to MySQL successfully.");
               menuLoop(var1);
               System.out.println("Goodbye!");
            } catch (Throwable var5) {
               if (var1 != null) {
                  try {
                     var1.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }
               }

               throw var5;
            }

            if (var1 != null) {
               var1.close();
            }

            return;
         }

         if (var1 != null) {
            var1.close();
         }

      } catch (SQLException var6) {
         System.out.println("Error closing connection: " + var6.getMessage());
      }
   }

   static void menuLoop(Connection var0) {
      while(true) {
         System.out.println();
         System.out.println("--- BLOOD BANK MENU ---");
         System.out.println("1) Register Donor");
         System.out.println("2) Record Donation");
         System.out.println("3) Register Recipient");
         System.out.println("4) Issue Blood");
         System.out.println("5) View Inventory");
         System.out.println("0) Exit");
         System.out.print("Choice: ");
         switch (sc.nextLine().trim()) {
            case "1":
               registerDonor(var0);
               break;
            case "2":
               recordDonation(var0);
               break;
            case "3":
               registerRecipient(var0);
               break;
            case "4":
               issueBlood(var0);
               break;
            case "5":
               viewInventory(var0);
               break;
            case "0":
               return;
            default:
               System.out.println("Invalid option.");
         }
      }
   }

   static void registerDonor(Connection var0) {
      try {
         System.out.print("Donor ID: ");
         String var1 = sc.nextLine().trim();
         System.out.print("Name: ");
         String var2 = sc.nextLine().trim();
         System.out.print("Contact: ");
         String var3 = sc.nextLine().trim();
         System.out.print("Blood Type: ");
         String var4 = sc.nextLine().trim().toUpperCase();
         System.out.print("Age: ");
         int var5 = Integer.parseInt(sc.nextLine().trim());
         if (var5 < 18 || var5 > 65) {
            System.out.println("Donor age must be between 18 and 65 years.");
            return;
         }

         String var6 = "INSERT INTO donors (id, name, contact, blood_type, age) VALUES (?, ?, ?, ?, ?)";
         PreparedStatement var7 = var0.prepareStatement(var6);

         try {
            var7.setString(1, var1);
            var7.setString(2, var2);
            var7.setString(3, var3);
            var7.setString(4, var4);
            var7.setInt(5, var5);
            var7.executeUpdate();
            System.out.println("Donor registered successfully.");
         } catch (Throwable var11) {
            if (var7 != null) {
               try {
                  var7.close();
               } catch (Throwable var10) {
                  var11.addSuppressed(var10);
               }
            }

            throw var11;
         }

         if (var7 != null) {
            var7.close();
         }
      } catch (SQLException var12) {
         System.out.println("Error registering donor: " + var12.getMessage());
      } catch (NumberFormatException var13) {
         System.out.println("Invalid age. Please enter a valid integer.");
      }

   }

   static void recordDonation(Connection var0) {
      try {
         System.out.print("Donor ID: ");
         String var1 = sc.nextLine().trim();
         String var2 = "SELECT blood_type FROM donors WHERE id = ?";
         PreparedStatement var3 = var0.prepareStatement(var2);

         label120: {
            try {
               var3.setString(1, var1);
               ResultSet var4 = var3.executeQuery();

               label122: {
                  try {
                     if (!var4.next()) {
                        System.out.println("Donor not found.");
                        break label122;
                     }

                     String var5 = var4.getString("blood_type");
                     LocalDate var6 = LocalDate.now();
                     LocalDate var7 = var6.plusDays(42L);
                     String var8 = "U" + Math.abs(rnd.nextInt());
                     String var9 = "INSERT INTO blood_units (unit_id, blood_type, donor_id, donation_date, expiry_date) VALUES (?, ?, ?, ?, ?)";
                     PreparedStatement var10 = var0.prepareStatement(var9);

                     try {
                        var10.setString(1, var8);
                        var10.setString(2, var5);
                        var10.setString(3, var1);
                        var10.setDate(4, Date.valueOf(var6));
                        var10.setDate(5, Date.valueOf(var7));
                        var10.executeUpdate();
                     } catch (Throwable var19) {
                        if (var10 != null) {
                           try {
                              var10.close();
                           } catch (Throwable var17) {
                              var19.addSuppressed(var17);
                           }
                        }

                        throw var19;
                     }

                     if (var10 != null) {
                        var10.close();
                     }

                     String var23 = "UPDATE donors SET last_donation = ? WHERE id = ?";
                     PreparedStatement var11 = var0.prepareStatement(var23);

                     try {
                        var11.setDate(1, Date.valueOf(var6));
                        var11.setString(2, var1);
                        var11.executeUpdate();
                     } catch (Throwable var18) {
                        if (var11 != null) {
                           try {
                              var11.close();
                           } catch (Throwable var16) {
                              var18.addSuppressed(var16);
                           }
                        }

                        throw var18;
                     }

                     if (var11 != null) {
                        var11.close();
                     }

                     System.out.println("Donation recorded. Unit ID: " + var8);
                  } catch (Throwable var20) {
                     if (var4 != null) {
                        try {
                           var4.close();
                        } catch (Throwable var15) {
                           var20.addSuppressed(var15);
                        }
                     }

                     throw var20;
                  }

                  if (var4 != null) {
                     var4.close();
                  }
                  break label120;
               }

               if (var4 != null) {
                  var4.close();
               }
            } catch (Throwable var21) {
               if (var3 != null) {
                  try {
                     var3.close();
                  } catch (Throwable var14) {
                     var21.addSuppressed(var14);
                  }
               }

               throw var21;
            }

            if (var3 != null) {
               var3.close();
            }

            return;
         }

         if (var3 != null) {
            var3.close();
         }
      } catch (SQLException var22) {
         System.out.println("Error recording donation: " + var22.getMessage());
      }

   }

   static void registerRecipient(Connection var0) {
      try {
         System.out.print("Recipient ID: ");
         String var1 = sc.nextLine().trim();
         System.out.print("Name: ");
         String var2 = sc.nextLine().trim();
         System.out.print("Contact: ");
         String var3 = sc.nextLine().trim();
         System.out.print("Blood Type: ");
         String var4 = sc.nextLine().trim().toUpperCase();
         String var5 = "INSERT INTO recipients (id, name, contact, blood_type) VALUES (?, ?, ?, ?)";
         PreparedStatement var6 = var0.prepareStatement(var5);

         try {
            var6.setString(1, var1);
            var6.setString(2, var2);
            var6.setString(3, var3);
            var6.setString(4, var4);
            var6.executeUpdate();
            System.out.println("Recipient registered successfully.");
         } catch (Throwable var10) {
            if (var6 != null) {
               try {
                  var6.close();
               } catch (Throwable var9) {
                  var10.addSuppressed(var9);
               }
            }

            throw var10;
         }

         if (var6 != null) {
            var6.close();
         }
      } catch (SQLException var11) {
         System.out.println("Error registering recipient: " + var11.getMessage());
      }

   }

   static void issueBlood(Connection var0) {
      try {
         System.out.print("Recipient ID: ");
         String var1 = sc.nextLine().trim();
         String var2 = "SELECT blood_type FROM recipients WHERE id = ?";
         PreparedStatement var3 = var0.prepareStatement(var2);

         label213: {
            label214: {
               label235: {
                  try {
                     var3.setString(1, var1);
                     ResultSet var4 = var3.executeQuery();

                     label216: {
                        label217: {
                           label218: {
                              try {
                                 if (var4.next()) {
                                    String var5 = var4.getString("blood_type");
                                    System.out.print("Units required: ");

                                    int var6;
                                    try {
                                       var6 = Integer.parseInt(sc.nextLine().trim());
                                    } catch (NumberFormatException var27) {
                                       System.out.println("Invalid units number.");
                                       break label218;
                                    }

                                    if (var6 <= 0) {
                                       System.out.println("Units must be > 0.");
                                       break label217;
                                    }

                                    List var7 = compatibleDonorTypes(var5);
                                    ArrayList var8 = new ArrayList();
                                    Iterator var9 = var7.iterator();

                                    while(var9.hasNext()) {
                                       String var10 = (String)var9.next();
                                       if (var8.size() >= var6) {
                                          break;
                                       }

                                       int var11 = var6 - var8.size();
                                       String var12 = "SELECT unit_id FROM blood_units WHERE blood_type = ? AND expiry_date >= CURDATE() ORDER BY donation_date ASC LIMIT " + var11;
                                       PreparedStatement var13 = var0.prepareStatement(var12);

                                       String var15;
                                       try {
                                          var13.setString(1, var10);
                                          ResultSet var14 = var13.executeQuery();

                                          try {
                                             while(var14.next() && var8.size() < var6) {
                                                var15 = var14.getString("unit_id");
                                                var8.add(var15);
                                             }
                                          } catch (Throwable var25) {
                                             if (var14 != null) {
                                                try {
                                                   var14.close();
                                                } catch (Throwable var23) {
                                                   var25.addSuppressed(var23);
                                                }
                                             }

                                             throw var25;
                                          }

                                          if (var14 != null) {
                                             var14.close();
                                          }
                                       } catch (Throwable var26) {
                                          if (var13 != null) {
                                             try {
                                                var13.close();
                                             } catch (Throwable var22) {
                                                var26.addSuppressed(var22);
                                             }
                                          }

                                          throw var26;
                                       }

                                       if (var13 != null) {
                                          var13.close();
                                       }

                                       Iterator var31 = (new ArrayList(var8)).iterator();

                                       while(var31.hasNext()) {
                                          String var32 = (String)var31.next();
                                          var15 = "DELETE FROM blood_units WHERE unit_id = ?";
                                          PreparedStatement var16 = var0.prepareStatement(var15);

                                          try {
                                             var16.setString(1, var32);
                                             var16.executeUpdate();
                                          } catch (Throwable var24) {
                                             if (var16 != null) {
                                                try {
                                                   var16.close();
                                                } catch (Throwable var21) {
                                                   var24.addSuppressed(var21);
                                                }
                                             }

                                             throw var24;
                                          }

                                          if (var16 != null) {
                                             var16.close();
                                          }
                                       }
                                    }

                                    PrintStream var10000 = System.out;
                                    int var10001 = var8.size();
                                    var10000.println("Issued " + var10001 + " unit(s): " + String.valueOf(var8));
                                    break label216;
                                 }

                                 System.out.println("Recipient not found.");
                              } catch (Throwable var28) {
                                 if (var4 != null) {
                                    try {
                                       var4.close();
                                    } catch (Throwable var20) {
                                       var28.addSuppressed(var20);
                                    }
                                 }

                                 throw var28;
                              }

                              if (var4 != null) {
                                 var4.close();
                              }
                              break label235;
                           }

                           if (var4 != null) {
                              var4.close();
                           }
                           break label214;
                        }

                        if (var4 != null) {
                           var4.close();
                        }
                        break label213;
                     }

                     if (var4 != null) {
                        var4.close();
                     }
                  } catch (Throwable var29) {
                     if (var3 != null) {
                        try {
                           var3.close();
                        } catch (Throwable var19) {
                           var29.addSuppressed(var19);
                        }
                     }

                     throw var29;
                  }

                  if (var3 != null) {
                     var3.close();
                  }

                  return;
               }

               if (var3 != null) {
                  var3.close();
               }

               return;
            }

            if (var3 != null) {
               var3.close();
            }

            return;
         }

         if (var3 != null) {
            var3.close();
         }

      } catch (SQLException var30) {
         System.out.println("Error issuing blood: " + var30.getMessage());
      }
   }

   static void viewInventory(Connection var0) {
      try {
         String var1 = "SELECT blood_type, COUNT(*) AS count FROM blood_units WHERE expiry_date >= CURDATE() GROUP BY blood_type";
         PreparedStatement var2 = var0.prepareStatement(var1);

         try {
            ResultSet var3 = var2.executeQuery();

            try {
               System.out.println();
               System.out.println("Available Units:");
               LinkedHashMap var4 = new LinkedHashMap();

               while(var3.next()) {
                  var4.put(var3.getString("blood_type"), var3.getInt("count"));
               }

               String[] var5 = new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
               List var6 = Arrays.asList(var5);
               String[] var7 = var5;
               int var8 = var5.length;

               for(int var9 = 0; var9 < var8; ++var9) {
                  String var10 = var7[var9];
                  int var11 = (Integer)var4.getOrDefault(var10, 0);
                  System.out.printf("%s : %d units%n", var10, var11);
               }

               Iterator var17 = var4.entrySet().iterator();

               while(var17.hasNext()) {
                  Map.Entry var18 = (Map.Entry)var17.next();
                  if (!var6.contains(var18.getKey())) {
                     System.out.printf("%s : %d units (non-standard type)%n", var18.getKey(), var18.getValue());
                  }
               }
            } catch (Throwable var14) {
               if (var3 != null) {
                  try {
                     var3.close();
                  } catch (Throwable var13) {
                     var14.addSuppressed(var13);
                  }
               }

               throw var14;
            }

            if (var3 != null) {
               var3.close();
            }
         } catch (Throwable var15) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var12) {
                  var15.addSuppressed(var12);
               }
            }

            throw var15;
         }

         if (var2 != null) {
            var2.close();
         }
      } catch (SQLException var16) {
         System.out.println("Error viewing inventory: " + var16.getMessage());
      }

   }

   static List<String> compatibleDonorTypes(String var0) {
      if (var0 == null) {
         return Collections.emptyList();
      } else {
         switch (var0) {
            case "O-":
               return Arrays.asList("O-");
            case "O+":
               return Arrays.asList("O+", "O-");
            case "A-":
               return Arrays.asList("A-", "O-");
            case "A+":
               return Arrays.asList("A+", "A-", "O+", "O-");
            case "B-":
               return Arrays.asList("B-", "O-");
            case "B+":
               return Arrays.asList("B+", "B-", "O+", "O-");
            case "AB-":
               return Arrays.asList("AB-", "A-", "B-", "O-");
            case "AB+":
               return Arrays.asList("AB+", "AB-", "A+", "A-", "B+", "B-", "O+", "O-");
            default:
               return Collections.emptyList();
         }
      }
   }

   static {
      sc = new Scanner(System.in);
      rnd = new Random();
   }
}
