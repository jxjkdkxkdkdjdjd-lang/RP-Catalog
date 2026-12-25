package ru.rpcatalog;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.nio.file.*;
import java.util.Properties;

public class CatalogMod implements ClientModInitializer {
 public void onInitializeClient() {
  ClientCommandRegistrationCallback.EVENT.register((dispatcher,registry)->dispatcher.register(literal("rpcatalog").executes(ctx->{
   ctx.getSource().getClient().send(()->ctx.getSource().getClient().setScreen(new CatalogScreen())); return 1;
  })));
 }
 static class CatalogScreen extends Screen {
  String category="Мечи", selected="Стандарт";
  final Properties choices=new Properties();
  final Path path=Path.of("config","rp-catalog.properties");
  final String[] categories={"Мечи","Броня","Тотемы","Интерфейс","Частицы"};
  final String[] styles={"Стандарт","Вариант 1","Вариант 2","Вариант 3","Вариант 4","Вариант 5"};
  CatalogScreen(){super(Text.literal("RP Catalog"));try(var in=Files.newInputStream(path)){choices.load(in);}catch(Exception ignored){}}
  protected void init(){
   int left=width/2-160, top=height/2-85;
   for(int i=0;i<categories.length;i++){String c=categories[i];addDrawableChild(ButtonWidget.builder(Text.literal(c),b->{category=c;selected=choices.getProperty(c,"Стандарт");}).dimensions(left,top+i*24,90,20).build());}
   for(int i=0;i<styles.length;i++){String s=styles[i];addDrawableChild(ButtonWidget.builder(Text.literal(s),b->{selected=s;choices.setProperty(category,s);try{Files.createDirectories(path.getParent());try(var out=Files.newOutputStream(path)){choices.store(out,"RP Catalog");}}catch(Exception ignored){}}).dimensions(left+100+(i%2)*110,top+(i/2)*24,100,20).build());}
   addDrawableChild(ButtonWidget.builder(Text.literal("Сброс"),b->{selected="Стандарт";choices.remove(category);try{Files.createDirectories(path.getParent());try(var out=Files.newOutputStream(path)){choices.store(out,"RP Catalog");}}catch(Exception ignored){}}).dimensions(left+100,top+90,100,20).build());
  }
  public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
   ctx.fill(0,0,width,height,0x99000000);
   ctx.drawCenteredTextWithShadow(textRenderer,"RP Catalog — "+category,width/2,height/2-115,0xffffff);
   super.render(ctx,mouseX,mouseY,delta);
   ctx.drawTextWithShadow(textRenderer,"Выбрано: "+selected,width/2-60,height/2+30,0xffffff);
  }
  public boolean shouldPause(){return false;}
 }
}