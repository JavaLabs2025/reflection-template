https://www.baeldung.com/java-reflection
https://www.baeldung.com/java-new-custom-exception
https://www.javathinking.com/blog/how-can-i-get-a-list-of-all-the-implementations-of-an-interface-programmatically-in-java/
https://codingtechroom.com/question/how-to-retrieve-implementations-of-interface-java

по решению 
поля дефолтного конструктора перезаписываются

в байт-коде стирание выглядит как
PS C:\IDEA projects\reflection-template> & "C:\Program Files\Java\jdk-17.0.4.1\bin\javap.exe" -cp "C:\IDEA projects\reflection-template\build\classes\java\
main" -v org.example.demoForTypeErasing.Holder
Classfile /C:/IDEA projects/reflection-template/build/classes/java/main/org/example/demoForTypeErasing/Holder.class
Last modified 15 фхъ. 2026 у.; size 917 bytes
SHA-256 checksum 6154c5bdd0998b34226232eb6b0d851fddff2c9e3c059042296ffd894f084222
Compiled from "Holder.java"
public class org.example.demoForTypeErasing.Holder
minor version: 0
major version: 61
flags: (0x0021) ACC_PUBLIC, ACC_SUPER
this_class: #8                          // org/example/demoForTypeErasing/Holder
super_class: #2                         // java/lang/Object
interfaces: 0, fields: 3, methods: 4, attributes: 1
Constant pool:
#1 = Methodref          #2.#3          // java/lang/Object."<init>":()V
#2 = Class              #4             // java/lang/Object
#3 = NameAndType        #5:#6          // "<init>":()V
#4 = Utf8               java/lang/Object
#5 = Utf8               <init>
#6 = Utf8               ()V
#7 = Fieldref           #8.#9          // org/example/demoForTypeErasing/Holder.concrete:Ljava/util/List;
#8 = Class              #10            // org/example/demoForTypeErasing/Holder
#9 = NameAndType        #11:#12        // concrete:Ljava/util/List;
#10 = Utf8               org/example/demoForTypeErasing/Holder
#11 = Utf8               concrete
#12 = Utf8               Ljava/util/List;
#13 = Fieldref           #8.#14         // org/example/demoForTypeErasing/Holder.wildcard:Ljava/util/List;
#14 = NameAndType        #15:#12        // wildcard:Ljava/util/List;
#15 = Utf8               wildcard
#16 = Fieldref           #8.#17         // org/example/demoForTypeErasing/Holder.ints:Ljava/util/List;
#17 = NameAndType        #18:#12        // ints:Ljava/util/List;
#18 = Utf8               ints
#19 = Utf8               Signature
#20 = Utf8               Ljava/util/List<Ljava/lang/String;>;
#21 = Utf8               Ljava/util/List<*>;
#22 = Utf8               Ljava/util/List<Ljava/lang/Integer;>;
#23 = Utf8               Code
#24 = Utf8               LineNumberTable
#25 = Utf8               LocalVariableTable
#26 = Utf8               this
#27 = Utf8               Lorg/example/demoForTypeErasing/Holder;
#28 = Utf8               getConcrete
#29 = Utf8               ()Ljava/util/List;
#30 = Utf8               ()Ljava/util/List<Ljava/lang/String;>;
#31 = Utf8               getWildcard
#32 = Utf8               ()Ljava/util/List<*>;
#33 = Utf8               getInts
#34 = Utf8               ()Ljava/util/List<Ljava/lang/Integer;>;
#35 = Utf8               SourceFile
#36 = Utf8               Holder.java
{
public org.example.demoForTypeErasing.Holder();
descriptor: ()V
flags: (0x0001) ACC_PUBLIC
Code:
stack=1, locals=1, args_size=1
0: aload_0
1: invokespecial #1                  // Method java/lang/Object."<init>":()V
4: return
LineNumberTable:
line 5: 0
LocalVariableTable:
Start  Length  Slot  Name   Signature
0       5     0  this   Lorg/example/demoForTypeErasing/Holder;

public java.util.List<java.lang.String> getConcrete();
descriptor: ()Ljava/util/List;
flags: (0x0001) ACC_PUBLIC
Code:
stack=1, locals=1, args_size=1
0: aload_0
1: getfield      #7                  // Field concrete:Ljava/util/List;
4: areturn
LineNumberTable:
line 10: 0
LocalVariableTable:
Start  Length  Slot  Name   Signature
0       5     0  this   Lorg/example/demoForTypeErasing/Holder;
Signature: #30                          // ()Ljava/util/List<Ljava/lang/String;>;

public java.util.List<?> getWildcard();
descriptor: ()Ljava/util/List;
flags: (0x0001) ACC_PUBLIC
Code:
stack=1, locals=1, args_size=1
0: aload_0
1: getfield      #13                 // Field wildcard:Ljava/util/List;
4: areturn
LineNumberTable:
line 11: 0
LocalVariableTable:
4: areturn
LineNumberTable:
line 12: 0
LocalVariableTable:
Start  Length  Slot  Name   Signature
0       5     0  this   Lorg/example/demoForTypeErasing/Holder;
Signature: #34                          // ()Ljava/util/List<Ljava/lang/Integer;>;
}
SourceFile: "Holder.java"
