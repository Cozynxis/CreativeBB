package dev.cozynxis.creativebb;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public final class CreativeBBScreen extends Screen {
    private static final String[] TABS = {"All items","Building","Decoration","Nature","Redstone","Tools","Equipment","Food","Materials","Favorites","Recent"};
    private final Screen previous;
    private final List<Item> items = new ArrayList<>();
    private List<Item> results = new ArrayList<>();
    private EditBox search;
    private String query = "";
    private int category = 0, page = 0, hotbar = 0;
    private int left, top, w, h, gx, gy, cols, rows;
    private Item hovered;
    private final long opened = System.currentTimeMillis();

    public CreativeBBScreen(Screen previous) {
        super(Component.literal("CreativeBB"));
        this.previous = previous;
        for (Item item : BuiltInRegistries.ITEM) {
            if (item != Items.AIR && !item.getDefaultInstance().isEmpty()) items.add(item);
        }
        items.sort(Comparator.comparing(i -> i.getDefaultInstance().getHoverName().getString().toLowerCase(Locale.ROOT)));
        updateResults();
    }

    @Override protected void init() {
        w = Math.min(590, width - 16); h = Math.min(380, height - 16);
        left = (width - w)/2; top = (height-h)/2;
        gx = left + 135; gy = top + 82;
        cols = Math.max(1,(w - 155)/26); rows = Math.max(1,(h-154)/26);
        search = new EditBox(font,gx,top+47,Math.max(40,w-156),19,Component.literal("Search items"));
        search.setHint(Component.literal("Search items or registry ID..."));
        search.setMaxLength(100);
        search.setValue(query);
        search.setResponder(s -> { query=s.toLowerCase(Locale.ROOT); page=0; updateResults(); });
        addRenderableWidget(search);
        if (minecraft != null && minecraft.player != null) hotbar=minecraft.player.getInventory().getSelectedSlot();
        updateResults();
    }

    private void updateResults() {
        List<Item> found = new ArrayList<>();
        for (Item item : items) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            String name = item.getDefaultInstance().getHoverName().getString().toLowerCase(Locale.ROOT);
            if (!name.contains(query) && !id.toString().contains(query)) continue;
            if (category==9 && !CreativeBBState.FAVORITES.contains(id)) continue;
            if (category==10 && !CreativeBBState.RECENTS.contains(id)) continue;
            if (category>0 && category<9 && !match(category,id.getPath())) continue;
            found.add(item);
        }
        if (category==10) {
            List<ResourceLocation> ordered = new ArrayList<>(CreativeBBState.RECENTS);
            found.sort((a,b)->Integer.compare(ordered.indexOf(BuiltInRegistries.ITEM.getKey(b)),ordered.indexOf(BuiltInRegistries.ITEM.getKey(a))));
        }
        results=found; page=Math.min(page,Math.max(0,(found.size()-1)/pageSize()));
    }

    private boolean match(int category,String id) {
        String[] tokens=switch(category) {
            case 1 -> new String[]{"planks","stairs","slab","brick","concrete","terracotta","stone","glass","wood","log","wall","block"};
            case 2 -> new String[]{"door","trapdoor","fence","banner","carpet","bed","flower_pot","painting","sign","lantern","candle"};
            case 3 -> new String[]{"sapling","leaves","flower","grass","seed","dirt","sand","coral","moss","vine","crop","fern"};
            case 4 -> new String[]{"redstone","piston","observer","repeater","comparator","hopper","dispenser","dropper","lever","button","rail"};
            case 5 -> new String[]{"pickaxe","shovel","hoe","axe","fishing_rod","shears","flint_and_steel","brush","bucket"};
            case 6 -> new String[]{"helmet","chestplate","leggings","boots","shield","sword","bow","arrow","trident","mace"};
            case 7 -> new String[]{"apple","bread","beef","pork","chicken","fish","cookie","cake","stew","carrot","potato","melon","berry"};
            case 8 -> new String[]{"ingot","nugget","diamond","emerald","coal","stick","string","leather","paper","shard","crystal","dust"};
            default -> new String[]{};
        };
        for (String token:tokens) if(id.contains(token)) return true;
        return false;
    }
    private int pageSize() {return Math.max(1,cols*rows);}
    private int maxPage() {return Math.max(0,(results.size()-1)/pageSize());}
    private boolean inside(double mx,double my,int x,int y,int bw,int bh) {return mx>=x&&mx<x+bw&&my>=y&&my<y+bh;}

    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta) {
        renderBackground(g,mouseX,mouseY,delta);
        int alpha=(int)Math.min(178,(System.currentTimeMillis()-opened)*178/220);
        g.fill(0,0,width,height,(alpha<<24)|0x070C19);
        g.fillGradient(left,top,left+w,top+h,0xF0141825,0xFA1C3048);
        g.fill(left,top,left+3,top+h,0xFF64D9F5);
        g.fill(left+118,top+40,left+119,top+h-12,0xFF35465B);
        g.drawString(font,"CREATIVE",left+14,top+13,0xFFFFFFFF);
        g.drawString(font,"BB",left+78,top+13,0xFF64D9F5);
        g.drawString(font,"v0.1",left+14,top+28,0xFF93A5C1);
        g.drawString(font,TABS[category],gx,top+19,0xFFFFFFFF);
        g.drawString(font,results.size()+" items",left+w-72,top+20,0xFFB0C0D6);
        for(int i=0;i<TABS.length;i++) {
            int ty=top+49+i*22;
            if(ty+19>top+h-40) break;
            boolean active=i==category;
            if(active||inside(mouseX,mouseY,left+9,ty,104,20))
                g.fill(left+9,ty,left+113,ty+20,active?0xFF31566B:0xAA344357);
            if(active)g.fill(left+9,ty,left+12,ty+20,0xFF64D9F5);
            g.drawString(font,TABS[i],left+17,ty+6,active?0xFFFFFFFF:0xFFB4C3D5);
        }
        hovered=null;
        g.enableScissor(gx,gy,left+w-10,top+h-62);
        for(int i=page*pageSize();i<Math.min(results.size(),(page+1)*pageSize());i++){
            int local=i-page*pageSize(),x=gx+(local%cols)*26,y=gy+(local/cols)*26;
            boolean over=inside(mouseX,mouseY,x,y,24,24);
            g.fill(x,y,x+24,y+24,over?0xFF496980:0xFF273448);
            if(over)g.fill(x,y+22,x+24,y+24,0xFF64D9F5);
            Item item=results.get(i);
            g.renderItem(item.getDefaultInstance(),x+4,y+4);
            if(CreativeBBState.FAVORITES.contains(BuiltInRegistries.ITEM.getKey(item)))g.fill(x+19,y+2,x+22,y+5,0xFFFFD66C);
            if(over)hovered=item;
        }
        g.disableScissor();
        int fy=top+h-56;
        g.fill(gx,fy,left+w-12,fy+1,0xFF40516A);
        g.drawString(font,"Hotbar slot:",gx,fy+9,0xFFB9CBE0);
        for(int i=0;i<9;i++){
            int x=gx+72+i*20;
            if(x+18>left+w-10)break;
            g.fill(x,fy+5,x+18,fy+22,i==hotbar?0xFF518EA4:0xFF344257);
            g.drawString(font,""+(i+1),x+5,fy+9,0xFFFFFFFF);
        }
        g.drawString(font,"Left: 1   Right: stack   Middle: favorite   Wheel: pages",gx,fy+30,0xFF91A4C1);
        g.drawString(font,"< "+(page+1)+"/"+(maxPage()+1)+" >",left+w-78,fy+9,0xFFFFFFFF);
        super.render(g,mouseX,mouseY,delta);
        if(hovered!=null){
            ResourceLocation id=BuiltInRegistries.ITEM.getKey(hovered);
            g.setTooltipForNextFrame(Component.literal(hovered.getDefaultInstance().getHoverName().getString()+" ["+id+"]"),mouseX,mouseY);
        }
    }

    @Override public boolean mouseClicked(MouseButtonEvent event,boolean doubleClick){
        double mx=event.x(),my=event.y();int button=event.button();
        if(button==0){
            for(int i=0;i<TABS.length;i++){
                int y=top+49+i*22;
                if(y+19<=top+h-40 && inside(mx,my,left+9,y,104,20)){category=i;page=0;updateResults();return true;}
            }
            int fy=top+h-56;
            for(int i=0;i<9;i++)if(inside(mx,my,gx+72+i*20,fy+5,18,17)){hotbar=i;return true;}
            if(inside(mx,my,left+w-78,fy,18,24)){page=Math.max(0,page-1);return true;}
            if(inside(mx,my,left+w-28,fy,23,24)){page=Math.min(maxPage(),page+1);return true;}
        }
        if(inside(mx,my,gx,gy,cols*26,rows*26)){
            int index=page*pageSize()+((int)(my-gy)/26)*cols+(int)(mx-gx)/26;
            if(index>=0&&index<results.size()){
                Item item=results.get(index);
                if(button==GLFW.GLFW_MOUSE_BUTTON_MIDDLE){
                    CreativeBBState.toggle(BuiltInRegistries.ITEM.getKey(item));updateResults();
                }else if(button==GLFW.GLFW_MOUSE_BUTTON_LEFT||button==GLFW.GLFW_MOUSE_BUTTON_RIGHT){
                    give(item,button==GLFW.GLFW_MOUSE_BUTTON_RIGHT);
                }
                return true;
            }
        }
        return super.mouseClicked(event,doubleClick);
    }

    private void give(Item item,boolean full){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null||mc.gameMode==null||!mc.player.getAbilities().instabuild)return;
        ItemStack stack=item.getDefaultInstance().copy();
        stack.setCount(full?stack.getMaxStackSize():1);
        mc.player.getInventory().setItem(hotbar,stack.copy());
        mc.gameMode.handleCreativeModeItemAdd(stack.copy(),36+hotbar);
        CreativeBBState.record(BuiltInRegistries.ITEM.getKey(item));
        if(category==10)updateResults();
    }

    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical){
        if(vertical!=0){page=Math.max(0,Math.min(maxPage(),page-(int)Math.signum(vertical)));return true;}
        return super.mouseScrolled(mx,my,horizontal,vertical);
    }
    @Override public boolean keyPressed(KeyEvent event){
        if(event.key()==GLFW.GLFW_KEY_ESCAPE){onClose();return true;}
        if(search!=null&&search.isFocused())return super.keyPressed(event);
        if(event.key()>=GLFW.GLFW_KEY_1&&event.key()<=GLFW.GLFW_KEY_9){hotbar=event.key()-GLFW.GLFW_KEY_1;return true;}
        if(event.key()==GLFW.GLFW_KEY_LEFT){page=Math.max(0,page-1);return true;}
        if(event.key()==GLFW.GLFW_KEY_RIGHT){page=Math.min(maxPage(),page+1);return true;}
        if(event.key()==GLFW.GLFW_KEY_F&&hovered!=null){CreativeBBState.toggle(BuiltInRegistries.ITEM.getKey(hovered));updateResults();return true;}
        return super.keyPressed(event);
    }
    @Override public void onClose(){if(minecraft!=null)minecraft.setScreen(previous);}
    @Override public boolean isPauseScreen(){return false;}
}
