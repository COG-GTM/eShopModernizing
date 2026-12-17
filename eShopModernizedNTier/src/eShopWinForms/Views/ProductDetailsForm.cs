using System;
using System.Drawing;
using System.Globalization;
using System.Windows.Forms;
using eShopWinForms.eShopServiceReference;

namespace eShopWinForms
{
    /*
     * Shows the details of a single catalog item. The user can switch to edit mode and save
     * name, description and price; the caller persists the edited item when the dialog returns OK.
     */
    public partial class ProductDetailsForm : Form
    {
        private const decimal MaxPrice = 1000000m;
        private readonly CatalogItem _item;
        private readonly string _originalPriceText;

        public ProductDetailsForm(CatalogItem item, int stockToday, Image picture, bool lowStock)
        {
            InitializeComponent();
            _item = item;

            Text = String.Format("Product details - {0}", item.Name);
            pictureBox.Image = picture;
            idValue.Text = item.Id.ToString();
            nameInput.Text = item.Name;
            descriptionInput.Text = item.Description;
            priceInput.Text = item.Price.ToString("F2", CultureInfo.InvariantCulture);
            _originalPriceText = priceInput.Text;
            brandValue.Text = item.CatalogBrand != null ? item.CatalogBrand.Brand : item.CatalogBrandId.ToString();
            typeValue.Text = item.CatalogType != null ? item.CatalogType.Type : item.CatalogTypeId.ToString();
            stockValue.Text = lowStock ? String.Format("{0} units - LOW STOCK", stockToday) : String.Format("{0} units", stockToday);
            stockValue.ForeColor = lowStock ? Color.DarkRed : Color.DarkGreen;

            SetEditMode(false);
        }

        private void SetEditMode(bool editing)
        {
            nameInput.ReadOnly = !editing;
            descriptionInput.ReadOnly = !editing;
            priceInput.ReadOnly = !editing;
            editButton.Enabled = !editing;
            saveButton.Enabled = editing;
            modeLabel.Text = editing ? "Editing - change the fields and click Save" : "View mode - click Edit to change this product";
            modeLabel.ForeColor = editing ? Color.DarkOrange : Color.DimGray;
            if (editing)
                nameInput.Focus();
        }

        private void editButton_Click(object sender, EventArgs e)
        {
            SetEditMode(true);
        }

        private void saveButton_Click(object sender, EventArgs e)
        {
            decimal price;
            if (String.IsNullOrWhiteSpace(nameInput.Text) || !decimal.TryParse(priceInput.Text, NumberStyles.AllowDecimalPoint, CultureInfo.InvariantCulture, out price) || price > MaxPrice)
            {
                MessageBox.Show("Please enter a name and a valid price (e.g. 19.50).", "Invalid product", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }

            _item.Name = nameInput.Text.Trim();
            _item.Description = descriptionInput.Text.Trim();
            if (priceInput.Text != _originalPriceText)
                _item.Price = price;
            DialogResult = DialogResult.OK;
            Close();
        }
    }
}
