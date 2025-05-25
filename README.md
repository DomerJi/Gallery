![效果图](https://github.com/DomerJi/Gallery/blob/master/20250525-132819.gif)

两个类实现：GalleryRecyclerView和GalleryLayoutManger

1、GalleryRecyclerView 负责手势的监听

2、GalleryLayoutManger 负责item的间距绘制

3、修改列数 


#列数缩放范围支持【1~9+】出现在屏幕的列数越多绘制越慢[GalleryLayoutManger]

(''int[] steps = new int[]{1, 2, 4, 6, 8};')
