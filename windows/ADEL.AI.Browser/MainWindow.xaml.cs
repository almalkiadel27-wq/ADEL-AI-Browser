using System;
using System.Windows;
using System.Windows.Input;
using Microsoft.Web.WebView2.Core;

namespace ADEL.AI.Browser;

public partial class MainWindow : Window
{
    private const string HomeUrl = "https://duckduckgo.com";

    public MainWindow()
    {
        InitializeComponent();
        Loaded += MainWindow_Loaded;
    }

    private async void MainWindow_Loaded(object sender, RoutedEventArgs e)
    {
        try
        {
            await Browser.EnsureCoreWebView2Async();
            Browser.CoreWebView2.Settings.AreDefaultContextMenusEnabled = true;
            Browser.CoreWebView2.Settings.AreDevToolsEnabled = false;
            Browser.CoreWebView2.Settings.IsStatusBarEnabled = false;
            Browser.CoreWebView2.NavigationStarting += (_, args) =>
            {
                StatusText.Text = "جارٍ تحميل الصفحة…";
                AddressBox.Text = args.Uri;
            };
            Browser.CoreWebView2.NavigationCompleted += (_, args) =>
            {
                StatusText.Text = args.IsSuccess ? "تم تحميل الصفحة" : "تعذر تحميل الصفحة";
                if (Browser.Source is not null) AddressBox.Text = Browser.Source.ToString();
            };
            Browser.CoreWebView2.Navigate(HomeUrl);
        }
        catch
        {
            StatusText.Text = "يلزم تثبيت Microsoft Edge WebView2 Runtime.";
            MessageBox.Show("يلزم تثبيت Microsoft Edge WebView2 Runtime لتشغيل المتصفح.", "ADEL AI Browser", MessageBoxButton.OK, MessageBoxImage.Information);
        }
    }

    private void NavigateFromAddress()
    {
        if (Browser.CoreWebView2 is null) return;
        var input = AddressBox.Text.Trim();
        if (string.IsNullOrWhiteSpace(input)) return;
        string target;
        if (Uri.TryCreate(input, UriKind.Absolute, out var uri) &&
            (uri.Scheme == Uri.UriSchemeHttp || uri.Scheme == Uri.UriSchemeHttps))
            target = uri.ToString();
        else if (input.Contains(' ') || !input.Contains('.'))
            target = "https://duckduckgo.com/?q=" + Uri.EscapeDataString(input);
        else
            target = "https://" + input;
        Browser.CoreWebView2.Navigate(target);
    }

    private void Go_Click(object sender, RoutedEventArgs e) => NavigateFromAddress();
    private void AddressBox_KeyDown(object sender, KeyEventArgs e)
    {
        if (e.Key == Key.Enter) NavigateFromAddress();
    }
    private void Back_Click(object sender, RoutedEventArgs e)
    {
        if (Browser.CanGoBack) Browser.GoBack();
    }
    private void Forward_Click(object sender, RoutedEventArgs e)
    {
        if (Browser.CanGoForward) Browser.GoForward();
    }
    private void Refresh_Click(object sender, RoutedEventArgs e) => Browser.Reload();
    private void Home_Click(object sender, RoutedEventArgs e)
    {
        if (Browser.CoreWebView2 is not null) Browser.CoreWebView2.Navigate(HomeUrl);
    }
}
