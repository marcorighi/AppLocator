package org.applocator;

import static org.applocator.UiText.tr;

import android.content.Context;
import android.graphics.*;
import android.text.*;
import android.view.View;

/** Schematic launcher grid, not a screenshot. */
public final class HomeMapView extends View {
    private final HomeMap map;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint text=new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private float cellHeight;
    public HomeMapView(Context context,HomeMap map){
        super(context);this.map=map;density=getResources().getDisplayMetrics().density;
        setContentDescription(tr("Mappa schematica. Evidenziato: ")+HomeMap.label(map.target));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }
    private float dp(float value){return value*density;}
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        int width=MeasureSpec.getSize(widthSpec);
        if(map.pixelMode()){
            float h=map.dockOnly?Math.max(1,dockBottom()-dockTop()):map.screenHeight;
            int height=(int)Math.ceil(width*h/map.screenWidth);
            setMeasuredDimension(resolveSize(width,widthSpec),resolveSize(height,heightSpec));return;
        }
        int cols=map.dockOnly?map.dockColumns:map.columns;
        cellHeight=Math.min(dp(75),Math.max(dp(45),width/(float)cols*1.05f));
        int h=(int)Math.ceil((map.dockOnly?0:map.rows*cellHeight+dp(12))+(map.dockColumns>0&&map.dockColumns<=20?cellHeight:0)+dp(4));
        setMeasuredDimension(resolveSize(width,widthSpec),resolveSize(h,heightSpec));
    }
    private void fill(Canvas c,RectF r,int color,float radius){paint.setStyle(Paint.Style.FILL);paint.setColor(color);c.drawRoundRect(r,radius,radius,paint);}
    private void grid(Canvas c,int cols,int rows,float y){
        float w=getWidth()/(float)cols;
        for(int r=0;r<rows;r++)for(int col=0;col<cols;col++){
            RectF rect=new RectF(col*w+dp(2),y+r*cellHeight+dp(2),(col+1)*w-dp(2),y+(r+1)*cellHeight-dp(2));
            fill(c,rect,0xfff4f5f6,dp(5));
        }
    }
    private void item(Canvas c,LauncherIndex.Item i,int cols,float offset){
        boolean selected=i.id==map.target.id;
        float w=getWidth()/(float)cols;
        RectF r=new RectF(i.x*w+dp(2),offset+i.y*cellHeight+dp(2),(i.x+i.spanX)*w-dp(2),offset+(i.y+i.spanY)*cellHeight-dp(2));
        fill(c,r,selected?0xffd8f7e7:0xffe7e9ec,dp(5));
        if(selected){paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setColor(0xff087943);c.drawRoundRect(r,dp(5),dp(5),paint);paint.setStyle(Paint.Style.FILL);}
        boolean widget=i.type.equals("WIDGET");
        float cx=r.centerX(),top=r.top+dp(5),symbol=Math.min(dp(20),Math.min(r.width()/3,r.height()/3));
        if(!widget){
            if(i.type.equals("FOLDER")){
                fill(c,new RectF(cx-symbol/2,top,cx,top+symbol*.35f),selected?0xff087943:0xff9ca3af,dp(2));
                fill(c,new RectF(cx-symbol/2,top+symbol*.2f,cx+symbol/2,top+symbol*.9f),selected?0xff087943:0xff9ca3af,dp(2));
            }else {paint.setColor(selected?0xff087943:0xff9ca3af);c.drawCircle(cx,top+symbol/2,symbol*.42f,paint);}
        }
        text.setColor(selected?0xff064c2a:0xff505966);text.setTextSize(Math.min(dp(12),Math.max(dp(8),w/7)));text.setTypeface(selected?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
        int tw=Math.max(1,(int)(r.width()-dp(6)));
        String label=HomeMap.label(i);
        StaticLayout layout=StaticLayout.Builder.obtain(label,0,label.length(),text,tw).setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(false).setMaxLines(2).setEllipsize(TextUtils.TruncateAt.END).build();
        float ty=widget?r.centerY()-layout.getHeight()/2f:top+symbol+dp(2);
        c.save();c.clipRect(r);c.translate(r.left+dp(3),ty);layout.draw(c);c.restore();
    }
    private int dockTop(){int top=map.screenHeight;for(var i:map.dock)top=Math.min(top,i.top);return top;}
    private int dockBottom(){int bottom=0;for(var i:map.dock)bottom=Math.max(bottom,i.bottom);return bottom;}
    private void pixelItem(Canvas c,LauncherIndex.Item i,float scale,float origin){
        boolean selected=i.id==map.target.id;
        RectF r=new RectF(i.left*scale,(i.top-origin)*scale,i.right*scale,(i.bottom-origin)*scale);
        r.inset(dp(1),dp(1));if(r.width()<=0||r.height()<=0)return;
        fill(c,r,selected?0xffd8f7e7:0xffe7e9ec,dp(5));
        if(selected){paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setColor(0xff087943);c.drawRoundRect(r,dp(5),dp(5),paint);paint.setStyle(Paint.Style.FILL);}
        text.setColor(selected?0xff064c2a:0xff505966);text.setTextSize(Math.min(dp(12),Math.max(dp(8),r.width()/7)));text.setTypeface(selected?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
        String label=HomeMap.label(i);int tw=Math.max(1,(int)(r.width()-dp(4)));
        StaticLayout layout=StaticLayout.Builder.obtain(label,0,label.length(),text,tw).setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(false).setMaxLines(3).setEllipsize(TextUtils.TruncateAt.END).build();
        c.save();c.clipRect(r);c.translate(r.left+dp(2),r.centerY()-layout.getHeight()/2f);layout.draw(c);c.restore();
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);c.drawColor(0xffffffff);
        if(map.pixelMode()){
            float scale=getWidth()/(float)map.screenWidth,origin=map.dockOnly?dockTop():0;
            if(!map.dockOnly)for(var i:map.home)pixelItem(c,i,scale,origin);
            for(var i:map.dock)pixelItem(c,i,scale,origin);
            return;
        }
        float dockY=0;
        if(!map.dockOnly){grid(c,map.columns,map.rows,0);for(var i:map.home)item(c,i,map.columns,0);dockY=map.rows*cellHeight+dp(12);paint.setColor(0xffd1d5db);paint.setStrokeWidth(dp(1));c.drawLine(0,dockY-dp(6),getWidth(),dockY-dp(6),paint);}
        if(map.dockColumns>0&&map.dockColumns<=20){grid(c,map.dockColumns,1,dockY);for(var i:map.dock)item(c,i,map.dockColumns,dockY);}
    }
}
