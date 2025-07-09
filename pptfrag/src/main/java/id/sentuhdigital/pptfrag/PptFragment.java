package id.sentuhdigital.pptfrag;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Parcelable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.openxml4j.opc.PackageAccess;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;

import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import and.awt.Dimension;
import id.sentuhdigital.pptfrag.pbdavey.Graphics2D;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link PptFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class PptFragment extends Fragment {

    private static final String ARG_PARAM1 = "pptParam";

    private String pptPath;
    private PagerAdapter mPagerAdapter;

    private GestureDetector mGestureDetector;
    private ScaleGestureDetector mScaleGestureDetector;

    private boolean mOnScale = false;
    private boolean mOnPagerScroll = false;

    private int slideCount = 0;
    private XSLFSlide[] slide;
    private Dimension pgsize;

    private ProgressDialog mProgressDialog;
    CustomViewPager mViewPager;

    public PptFragment() {
        // Required empty public constructor
    }

    public static PptFragment newInstance(String pptPath) {
        Log.i("EKHIW","EKHIW newInstance");
        PptFragment fragment = new PptFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, pptPath);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            pptPath = getArguments().getString(ARG_PARAM1);
            System.out.println("pptPath: " + pptPath);
        }
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ppt, container, false);

        System.setProperty("javax.xml.stream.XMLInputFactory",
                "com.sun.xml.stream.ZephyrParserFactory");
        System.setProperty("javax.xml.stream.XMLOutputFactory",
                "com.sun.xml.stream.ZephyrWriterFactory");
        System.setProperty("javax.xml.stream.XMLEventFactory",
                "com.sun.xml.stream.events.ZephyrEventFactory");

        Thread.currentThread().setContextClassLoader(
                getClass().getClassLoader());

        mViewPager = view.findViewById(R.id.customViewPager);
        mViewPager.setPageMargin(10);
        mViewPager.setPageMarginDrawable(new ColorDrawable(Color.BLACK));
        mViewPager.setOffscreenPageLimit(1);
        mViewPager.setOnPageChangeListener(mPageChangeListener);
        setupOnTouchListeners(mViewPager);

        mProgressDialog = new ProgressDialog(requireContext());
        mProgressDialog.setMessage("Loading");
        mProgressDialog.setIndeterminate(true);

        Log.e("PptFragment", "pptx2png Before Running");

        System.out.println("canRead -> " + new File(pptPath).canRead());

        if (new File(pptPath).canRead()) {
            Log.e("PptFragment", "after check pptPath canRead");
            loadFile(pptPath);
        } else {
            Log.e("PptFragment", "cannot read pptPath because permission MANAGE_EXTERNAL_STORAGE denied");
            Log.e("PptFragment", "please allow permission MANAGE_EXTERNAL_STORAGE in your app settings");
        }

        return view;
    }


    private void loadFile(String path) {
        try {
            pptx2png(path);
        } catch (IOException | InvalidFormatException e) {
            e.printStackTrace();
            Log.e("PptFragment", "Catch pptx2png: Running");
        }
    }

    @Nullable
    private LoadTask task;

    private static class LoadTask extends AsyncTask<String, Void, XMLSlideShow> {
        private final WeakReference<PptFragment> ref;

        LoadTask(PptFragment activity) {
            ref = new WeakReference<PptFragment>(activity);
        }

        protected void onPostExecute(XMLSlideShow result) {
            PptFragment activity = ref.get();
            if (isCancelled() || activity == null || activity.isDetached()) {
                return;
            }
            activity.onLoadComplete(result);
        }

        @Override
        protected XMLSlideShow doInBackground(String... paths) {
            String path = paths[0];
            long time = System.currentTimeMillis();
            XMLSlideShow ppt = null;
            try {
                ppt = new XMLSlideShow(OPCPackage.open(path,
                        PackageAccess.READ));
            } catch (InvalidFormatException e) {
                e.printStackTrace();
            }
            return ppt;
        }
    }

    private static class H extends Handler {
        private final WeakReference<PptFragment> ref;

        H(PptFragment activity) {
            ref = new WeakReference<PptFragment>(activity);
        }

        @Override
        public void handleMessage(Message msg) {
            PptFragment activity = ref.get();
            CustomViewPager mViewPager = activity == null ? null : activity.mViewPager;
            if (activity == null || mViewPager == null) {
                return;
            }
            switch (msg.what) {
                case 0: {
                    View v = (View) msg.obj;
                    v.invalidate();
//                    int position = msg.arg1;
//                    if (position == mViewPager.getCurrentItem()) {
//                        activity.setProgress(10000);
//                    }
                }
                break;
                case 1: {
                    int progress = msg.arg1;
                    int max = msg.arg2;
                    int p = (int) ((float) progress / max * 10000);
                    int position = (Integer) msg.obj;
                    if (position == mViewPager.getCurrentItem()) {

//                        activity.setProgress(p);
                    }
                }
                break;
                default:
                    break;
            }
        }
    }

    private void onLoadComplete(XMLSlideShow ppt) {

        pgsize = ppt.getPageSize();
        slide = ppt.getSlides();
        slideCount = slide.length;
        mProgressDialog.dismiss();
        mViewPager.setAdapter(mPagerAdapter);
    }

    private void pptx2png(final String path) throws IOException,
            InvalidFormatException {

        Log.e("PptFragment", "pptx2png: Running");

        mProgressDialog.show();

        task = new LoadTask(this);
        task.execute(path);

        final ExecutorService es = Executors.newSingleThreadExecutor();

        final H handler = new H(this);

        mPagerAdapter = new PagerAdapter() {

            @Override
            public void destroyItem(View container, int position, Object object) {
                ImageViewTouch view = (ImageViewTouch) object;

                view.getCanceled().set(true);
                Future<?> task = (Future<?>) view.getTag();
                task.cancel(false);

                ((ViewGroup) container).removeView(view);

                BitmapDrawable bitmapDrawable = (BitmapDrawable) view
                        .getDrawable();
                if (!bitmapDrawable.getBitmap().isRecycled()) {
                    bitmapDrawable.getBitmap().recycle();
                }

                mCache.remove(position);
            }

            @Override
            public Object instantiateItem(View container, final int position) {
                if (position == mViewPager.getCurrentItem()) {
//                    setProgressBarIndeterminate(true);
                }

                final ImageViewTouch imageView = new ImageViewTouch(
                        requireContext());
                imageView.setLayoutParams(new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.FILL_PARENT, ViewGroup.LayoutParams.FILL_PARENT));
                imageView.setBackgroundColor(Color.LTGRAY);
                imageView.setFocusableInTouchMode(true);

                String title = slide[position].getTitle();
                System.out.println("Rendering slide " + (position + 1)
                        + (title == null ? "" : ": " + title));

                Bitmap bmp = Bitmap.createBitmap((int) pgsize.getWidth(),
                        (int) pgsize.getHeight(), Bitmap.Config.RGB_565);
                Canvas canvas = new Canvas(bmp);
                Paint paint = new Paint();
                paint.setColor(Color.WHITE);
                paint.setFlags(Paint.ANTI_ALIAS_FLAG);
                canvas.drawPaint(paint);

                final Graphics2D graphics2d = new Graphics2D(canvas);

                final AtomicBoolean isCanceled = new AtomicBoolean(false);
                Runnable runnable = () -> {
                    // render
                    try {
                        slide[position].draw(graphics2d, isCanceled,
                                handler, position);
                        handler.sendMessage(Message.obtain(handler, 0,
                                position, 0, imageView));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                };


                Future<?> task = es.submit(runnable);
                imageView.setTag(task);
                imageView.setIsCanceled(isCanceled);
                imageView.setImageBitmapResetBase(bmp, true);

                ((ViewGroup) container).addView(imageView);

                mCache.put(position, imageView);

                Log.e("PptFragment", "instantiateItem: Complete");

                return imageView;
            }

            @Override
            public boolean isViewFromObject(View view, Object object) {
                return view == object;
            }

            @Override
            public int getCount() {
                return slide.length;
            }

            @Override
            public void startUpdate(View container) {
            }

            @Override
            public void finishUpdate(View container) {
            }

            @Override
            public Parcelable saveState() {
                return null;
            }

            @Override
            public void restoreState(Parcelable state, ClassLoader loader) {
            }
        };
    }

    HashMap<Integer, View> mCache = new HashMap<Integer, View>();

    public View getView(int position) {
        return mCache.get(position);
    }

    CustomViewPager.OnPageChangeListener mPageChangeListener = new CustomViewPager.OnPageChangeListener() {
        @SuppressLint({"ShowToast", "DefaultLocale"})
        @Override
        public void onPageSelected(int position, int prePosition) {
            ImageViewTouch preImageView = (ImageViewTouch) getView(prePosition);
            if (preImageView != null) {
                preImageView.setImageBitmapResetBase(
                        preImageView.mBitmapDisplayed.getBitmap(), true);
            }

//            Log.d(TAG, "onPageSelected: " + position);
//            if (mPreToast == null) {
//                mPreToast = Toast.makeText(this,
//                        String.format("%d/%d", position + 1, slideCount),
//                        Toast.LENGTH_SHORT);
//            } else {
//                mPreToast.cancel();
//                mPreToast.setText(String.format("%d/%d", position + 1,
//                        slideCount));
//                mPreToast.setDuration(Toast.LENGTH_SHORT);
//            }
//            mPreToast.show();
        }

        @Override
        public void onPageScrolled(int position, float positionOffset,
                                   int positionOffsetPixels) {
            mOnPagerScroll = true;
        }

        @Override
        public void onPageScrollStateChanged(int state) {
            if (state == CustomViewPager.SCROLL_STATE_DRAGGING) {
                mOnPagerScroll = true;
            } else if (state == CustomViewPager.SCROLL_STATE_SETTLING) {
                mOnPagerScroll = false;
            } else {
                mOnPagerScroll = false;
            }
        }

    };

    public ImageViewTouch getCurrentImageView() {
        return (ImageViewTouch) getView(mViewPager.getCurrentItem());
    }

    private class MyGestureListener extends
            GestureDetector.SimpleOnGestureListener {

        @Override
        public boolean onScroll(MotionEvent e1, MotionEvent e2,
                                float distanceX, float distanceY) {
            // Logger.d(TAG, "gesture onScroll");
            if (mOnScale) {
                return true;
            }
            ImageViewTouch imageView = getCurrentImageView();
            if (imageView != null) {
                imageView.panBy(-distanceX, -distanceY);

                // 超出边界效果去掉这个
                imageView.center(true, true);
            }

            return true;
        }

        @Override
        public boolean onSingleTapConfirmed(MotionEvent e) {
            return true;
        }

        @Override
        public boolean onDoubleTap(MotionEvent e) {
            ImageViewTouch imageView = getCurrentImageView();
            // Switch between the original scale and 3x scale.
            if (imageView.mBaseZoom < 1) {
                if (imageView.getScale() > 2F) {
                    imageView.zoomTo(1f);
                } else {
                    imageView.zoomToPoint(3f, e.getX(), e.getY());
                }
            } else {
                if (imageView.getScale() > (imageView.mMinZoom + imageView.mMaxZoom) / 2f) {
                    imageView.zoomTo(imageView.mMinZoom);
                } else {
                    imageView.zoomToPoint(imageView.mMaxZoom, e.getX(),
                            e.getY());
                }
            }

            return true;
        }
    }

    private class MyOnScaleGestureListener extends
            ScaleGestureDetector.SimpleOnScaleGestureListener {

        float currentScale;
        float currentMiddleX;
        float currentMiddleY;

        @Override
        public void onScaleEnd(ScaleGestureDetector detector) {

            final ImageViewTouch imageView = getCurrentImageView();

            if (currentScale > imageView.mMaxZoom) {
                imageView
                        .zoomToNoCenterWithAni(currentScale
                                        / imageView.mMaxZoom, 1, currentMiddleX,
                                currentMiddleY);
                currentScale = imageView.mMaxZoom;
                imageView.zoomToNoCenterValue(currentScale, currentMiddleX,
                        currentMiddleY);
            } else if (currentScale < imageView.mMinZoom) {
                // imageView.zoomToNoCenterWithAni(currentScale,
                // imageView.mMinZoom, currentMiddleX, currentMiddleY);
                currentScale = imageView.mMinZoom;
                imageView.zoomToNoCenterValue(currentScale, currentMiddleX,
                        currentMiddleY);
            } else {
                imageView.zoomToNoCenter(currentScale, currentMiddleX,
                        currentMiddleY);
            }

            imageView.center(true, true);

            // NOTE: 延迟修正缩放后可能移动问题
            imageView.postDelayed(() -> mOnScale = false, 300);
            // Logger.d(TAG, "gesture onScaleEnd");
        }

        @Override
        public boolean onScaleBegin(ScaleGestureDetector detector) {
            // Logger.d(TAG, "gesture onScaleStart");
            mOnScale = true;
            return true;
        }

        @Override
        public boolean onScale(ScaleGestureDetector detector, float mx, float my) {
            // Logger.d(TAG, "gesture onScale");
            ImageViewTouch imageView = getCurrentImageView();
            float ns = imageView.getScale() * detector.getScaleFactor();

            currentScale = ns;
            currentMiddleX = mx;
            currentMiddleY = my;

            if (detector.isInProgress()) {
                imageView.zoomToNoCenter(ns, mx, my);
            }
            return true;
        }
    }

    private void setupOnTouchListeners(View rootView) {
        mGestureDetector = new GestureDetector(requireContext(), new MyGestureListener(),
                null, true);
        mScaleGestureDetector = new ScaleGestureDetector(requireContext(),
                new MyOnScaleGestureListener());

        View.OnTouchListener rootListener = new View.OnTouchListener() {
            @SuppressLint("ClickableViewAccessibility")
            public boolean onTouch(View v, MotionEvent event) {
                // NOTE: gestureDetector may handle onScroll..
                if (!mOnScale) {
                    if (!mOnPagerScroll) {
                        try {
                            mGestureDetector.onTouchEvent(event);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
                if (!mOnPagerScroll) {
                    mScaleGestureDetector.onTouchEvent(event);
                }

                ImageViewTouch imageView = getCurrentImageView();
                if (!mOnScale && imageView != null
                        && imageView.mBitmapDisplayed.getBitmap() != null) {
                    Matrix m = imageView.getImageViewMatrix();
                    RectF rect = new RectF(0, 0, imageView.mBitmapDisplayed
                            .getBitmap().getWidth(), imageView.mBitmapDisplayed
                            .getBitmap().getHeight());
                    m.mapRect(rect);
                    // Logger.d(TAG, "rect.right: " + rect.right +
                    // ", rect.left: "
                    // + rect.left + ", imageView.getWidth(): "
                    // + imageView.getWidth());
                    // 图片超出屏幕范围后移动
                    if (!(rect.right > imageView.getWidth() + 0.1 && rect.left < -0.1)) {
                        try {
                            mViewPager.onTouchEvent(event);
                        } catch (Exception e) {
                            // why?
                            e.printStackTrace();
                        }
                    }
                }

                // We do not use the return value of
                // mGestureDetector.onTouchEvent because we will not receive
                // the "up" event if we return false for the "down" event.
                return true;
            }
        };

        rootView.setOnTouchListener(rootListener);
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mProgressDialog != null && mProgressDialog.isShowing()) {
            mProgressDialog.dismiss();
        }
        if (task != null) task.cancel(false);
        ImageViewTouch imageView = getCurrentImageView();
        if (imageView != null) {
            imageView.mBitmapDisplayed.recycle();
            imageView.clear();
        }

        slide = null;
        mPagerAdapter = null;
        mViewPager = null;
    }
}