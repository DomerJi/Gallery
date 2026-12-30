![xiaoguo](https://github.com/DomerJi/Gallery/blob/master/20250525_132819.gif)
gif 略显卡顿 ，真机非常流畅。


仿三星相册：相册列数实时跟随手势缩放进行变化，GridLayoutManger结合RecylerView 实现。

两个类实现：GalleryRecyclerView和GalleryLayoutManger

1、GalleryRecyclerView 负责手势的监听

2、GalleryLayoutManger 负责item的间距绘制

3、修改列数

#列数缩放范围支持【1~9+】出现在屏幕的列数越多绘制越慢[GalleryLayoutManger]

int[] steps = new int[]{1, 2, 4, 6, 8};
